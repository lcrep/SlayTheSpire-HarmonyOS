param([string]$Workshop)
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$bundled=!$Workshop
if ($bundled) { $Workshop=Join-Path $PSScriptRoot 'third_party/workshop' }
$assetRoot=Join-Path $PSScriptRoot 'mods/regent/assets'
. "$PSScriptRoot/mods/catalog.ps1"
function Read-JarText($archive,$name) {
    $reader=[IO.StreamReader]::new($archive.GetEntry($name).Open())
    try { $reader.ReadToEnd() } finally { $reader.Dispose() }
}
$inputs=[ordered]@{}
foreach ($mod in Get-ModCatalog) {
    if (!$mod.file) { continue }
    $id=$mod.id
    $folder=if ($bundled) { $Workshop } else { Join-Path $Workshop $mod.workshopId }
    $path=(Get-Item -LiteralPath (Join-Path $folder $mod.file)).FullName
    $hash=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash
    if ($bundled -and $hash -ne $mod.sha256) { throw "Bundled JAR differs from mods/catalog.json: $path" }
    $zip=[IO.Compression.ZipFile]::OpenRead($path)
    try {
        $meta=Read-JarText $zip 'ModTheSpire.json' | ConvertFrom-Json
        if ($meta.modid -cne $id) { throw "Wrong mod in $path" }
        if ($id -eq 'modthespire') {
            $pom=Read-JarText $zip 'META-INF/maven/com.evacipated.cardcrawl/ModTheSpire/pom.properties'
            if ($pom -notmatch '(?m)^version=([0-9.]+)\s*$') { throw 'Unknown ModTheSpire version' }
            $loader=[version]$Matches[1]
            $version=$loader.ToString()
        } else {
            if ($loader -lt [version]$meta.mts_version) { throw "$id needs ModTheSpire $($meta.mts_version)" }
            foreach ($dep in $meta.dependencies) {
                if (!$inputs.Contains($dep) -or $dep -cnotin $mod.requires) { throw "$id requires $dep" }
            }
            $version=$meta.version
        }
        if ($version -cne $mod.version) { throw "Review mods/catalog.json for $id $version (expected $($mod.version))" }
        $inputs[$id]=[ordered]@{version=$version; path=$path; sha256=$hash}
        "$id $version"
    } finally { $zip.Dispose() }
}

# Keep the original desktop.bin and its pinned digest untouched.
$dir=Join-Path $PSScriptRoot 'work/regent'
[IO.Directory]::CreateDirectory($dir) | Out-Null
$target=Join-Path $dir 'regent.bin'
$zip=[IO.Compression.ZipFile]::OpenRead($inputs.sts2_regent.path)
try {
    foreach ($lang in 'zhs','eng') {
        $cardPath="sts2_regent/localization/$lang/CardStrings.json"
        if (!$zip.GetEntry($cardPath)) { throw "Missing $lang cards" }
        $cards=if ($bundled) { [IO.File]::ReadAllText((Join-Path $assetRoot $cardPath)) }
               else { Read-JarText $zip $cardPath }
        if ($cards.Contains('[B]')) { throw "Regent $lang uses the blue token reserved for star rendering" }
    }
    $writer=[IO.BinaryWriter]::new([IO.File]::Create("$target.tmp"))
    $seen=[Collections.Generic.HashSet[string]]::new()
    try {
        # Regent-only prefix: format, entry count and SHA-256 of the unpackable payload.
        # Keep the cache key tied to the actual files, including local overrides.
        $writer.Write([Text.Encoding]::ASCII.GetBytes('RG01'))
        $writer.Write([uint32]0)
        $writer.Write([byte[]]::new(32))
        $payloadStart=$writer.BaseStream.Position
        $writer.Write([uint32]0x02340001)
        # Read editable local files in JAR order. With -Workshop read the supplied archive.
        foreach ($entry in $zip.Entries) {
            $name=$entry.FullName
            if (!$entry.Name -or !$name.StartsWith('sts2_regent/')) { continue }
            if ($name -cnotmatch '^sts2_regent/[a-zA-Z0-9_ ./-]+\.(png|atlas|skel|json)$' -or
                $name.Contains('..') -or !$seen.Add($name)) { throw "Unexpected resource $name" }
            $key=[Text.Encoding]::UTF8.GetBytes($name)
            $writer.Write([uint32]$key.Length)
            $stream=if ($name -ceq 'sts2_regent/images/character/select/button.png') {
                [IO.File]::OpenRead("$PSScriptRoot/mods/regent/button.png")
            } elseif ($bundled) {
                [IO.File]::OpenRead((Join-Path $assetRoot $name))
            } else { $entry.Open() }
            try {
                $length=if ($stream.CanSeek) { $stream.Length } else { $entry.Length }
                $writer.Write([uint32]$length)
                $writer.Write($key)
                $stream.CopyTo($writer.BaseStream)
            } finally { $stream.Dispose() }
        }
        foreach ($part in 'blade','blade_glow','blade_shine','outline_mask','decoration','hilt','hilt_2','star_center','spike','spike_2','trail') {
            $file=Get-Item -LiteralPath "$PSScriptRoot/mods/regent/blade/$part.png"
            if (!$file.Length) { throw "Empty blade texture: $part" }
            $name="sts2_regent/images/blade/$($file.Name)"
            if (!$seen.Add($name)) { throw "Duplicate resource $name" }
            $key=[Text.Encoding]::UTF8.GetBytes($name)
            $writer.Write([uint32]$key.Length)
            $writer.Write([uint32]$file.Length)
            $writer.Write($key)
            $writer.Write([IO.File]::ReadAllBytes($file.FullName))
        }
        $writer.Write([uint32]0)
        $writer.Flush()
        $writer.BaseStream.Position=$payloadStart
        $sha=[Security.Cryptography.SHA256]::Create()
        try { $digest=$sha.ComputeHash($writer.BaseStream) } finally { $sha.Dispose() }
        $writer.BaseStream.Position=4
        $writer.Write([uint32]$seen.Count)
        $writer.Write($digest)
    } finally { $writer.Dispose() }
    Move-Item -LiteralPath "$target.tmp" -Destination $target -Force
    $inputs | ConvertTo-Json -Depth 4 | Set-Content -LiteralPath "$dir/inputs.json" -Encoding UTF8
    "$($seen.Count) resources in $target"
} finally { $zip.Dispose() }
