param([string]$Workshop)
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$bundled=!$Workshop
if ($bundled) { $Workshop=Join-Path $PSScriptRoot 'third_party/workshop' }
$regent=Join-Path $PSScriptRoot 'mods/regent'
$assetRoot=Join-Path $regent 'assets'
. "$PSScriptRoot/mods/catalog.ps1"
function Read-JarText($archive,$name) {
    $reader=[IO.StreamReader]::new($archive.GetEntry($name).Open())
    try { $reader.ReadToEnd() } finally { $reader.Dispose() }
}
$inputs=[ordered]@{}
foreach ($mod in Get-ModCatalog) {
    if (!$mod.file -and !$mod.workshopFile) { continue }
    $id=$mod.id
    $zip=$null
    try {
        if ($bundled -and $id -eq 'sts2_regent') {
            $path=Join-Path $regent 'ModTheSpire.json'
            $meta=Get-Content -LiteralPath $path -Raw -Encoding UTF8 | ConvertFrom-Json
            $inputInfo=[ordered]@{source=(Get-Item -LiteralPath "$regent/src").FullName}
        } else {
            $folder=if ($bundled) { $Workshop } else { Join-Path $Workshop $mod.workshopId }
            $file=if ($mod.file) { $mod.file } else { $mod.workshopFile }
            $path=(Get-Item -LiteralPath (Join-Path $folder $file)).FullName
            $hash=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash
            if ($bundled -and $hash -ne $mod.sha256) { throw "Bundled JAR differs from mods/catalog.json: $path" }
            $zip=[IO.Compression.ZipFile]::OpenRead($path)
            $meta=Read-JarText $zip 'ModTheSpire.json' | ConvertFrom-Json
            $inputInfo=[ordered]@{path=$path; sha256=$hash}
        }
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
        $inputInfo.version=$version
        $inputs[$id]=$inputInfo
        "$id $version"
    } finally { if ($zip) { $zip.Dispose() } }
}

# Keep the original desktop.bin and its pinned digest untouched.
$dir=Join-Path $PSScriptRoot 'work/regent'
[IO.Directory]::CreateDirectory($dir) | Out-Null
$target=Join-Path $dir 'regent.bin'
$zip=$null
try {
    if ($bundled) {
        $names=Get-Content -LiteralPath "$regent/assets.list" -Encoding UTF8
    } else {
        $zip=[IO.Compression.ZipFile]::OpenRead($inputs.sts2_regent.path)
        $names=$zip.Entries | Where-Object { $_.Name -and $_.FullName.StartsWith('sts2_regent/') } |
            ForEach-Object FullName
    }
    foreach ($lang in 'zhs','eng') {
        $cardPath="sts2_regent/localization/$lang/CardStrings.json"
        if ($cardPath -cnotin $names) { throw "Missing $lang cards" }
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
        foreach ($name in $names) {
            if ($name -cnotmatch '^sts2_regent/[a-zA-Z0-9_ ./-]+\.(png|atlas|skel|json)$' -or
                $name.Contains('..') -or !$seen.Add($name)) { throw "Unexpected resource $name" }
            $key=[Text.Encoding]::UTF8.GetBytes($name)
            $writer.Write([uint32]$key.Length)
            $stream=if ($name -ceq 'sts2_regent/images/character/select/button.png') {
                [IO.File]::OpenRead("$PSScriptRoot/mods/regent/button.png")
            } elseif ($bundled) {
                [IO.File]::OpenRead((Join-Path $assetRoot $name))
            } else {
                $entry=$zip.GetEntry($name)
                $entry.Open()
            }
            try {
                $length=if ($stream.CanSeek) { $stream.Length } else { $entry.Length }
                if (!$length) { throw "Empty resource $name" }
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
} finally { if ($zip) { $zip.Dispose() } }
