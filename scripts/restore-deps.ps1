# Restore the exact build classpath. Only Maven libraries belong in this cache.
param(
    [string]$Repository='https://repo.maven.apache.org/maven2',
    [string]$SourceDirectory,
    [switch]$Offline,
    [switch]$PrintClasspath,
    [string]$CacheDir="$PSScriptRoot/../work/deps/java"
)
$ErrorActionPreference='Stop'
$ProgressPreference='SilentlyContinue'
$lock=Get-Content -LiteralPath "$PSScriptRoot/../dependencies.lock.json" -Raw | ConvertFrom-Json
$cache=[IO.Directory]::CreateDirectory($ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($CacheDir)).FullName
$paths=[Collections.Generic.List[string]]::new()
$restored=0
foreach ($entry in $lock.psobject.Properties) {
    if ($entry.Value -notmatch '^[0-9a-f]{64}$' -or
        $entry.Name -cnotmatch '^([a-zA-Z0-9_-]+(?:\.[a-zA-Z0-9_-]+)*):([a-zA-Z0-9_-]+):([0-9]+(?:\.[0-9]+)+)$') {
        throw "Invalid dependency lock entry: $($entry.Name)"
    }
    $group=$Matches[1].Replace('.','/')
    $artifact=$Matches[2]
    $version=$Matches[3]
    $name="$artifact-$version.jar"
    $path=Join-Path $cache $name
    if ($paths.Contains($path)) { throw "Duplicate JAR filename: $name" }
    $paths.Add($path)
    if ((Test-Path -LiteralPath $path -PathType Leaf) -and
        (Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash -eq $entry.Value) { continue }

    # Never publish a partial download or replace a cache entry before verifying it.
    $tmp="$path.$([guid]::NewGuid().ToString('N')).tmp"
    try {
        if ($SourceDirectory) {
            Copy-Item -LiteralPath (Join-Path $SourceDirectory $name) -Destination $tmp
        } elseif ($Offline) {
            throw "Missing or corrupt $name in $cache. Run scripts/restore-deps.ps1 online or with -SourceDirectory."
        } else {
            $url="$($Repository.TrimEnd('/'))/$group/$artifact/$version/$name"
            Write-Host "Restoring $name"
            Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $tmp -TimeoutSec 90
        }
        if ((Get-FileHash -LiteralPath $tmp -Algorithm SHA256).Hash -ne $entry.Value) {
            throw "SHA-256 mismatch for $name. Expected $($entry.Value)."
        }
        Move-Item -LiteralPath $tmp -Destination $path -Force
        $restored++
    } finally {
        if (Test-Path -LiteralPath $tmp) { Remove-Item -LiteralPath $tmp -Force }
    }
}
if (!$paths.Count) { throw 'Empty dependencies.lock.json' }
if ($PrintClasspath) {
    # A wildcard would silently include stale versions or unrelated files.
    $paths -join [IO.Path]::PathSeparator
} else {
    "Verified $($paths.Count) Java dependencies ($restored restored) in $cache"
}
