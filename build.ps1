param(
    [string]$Studio='D:\OpenHarmony\DevEco Studio',
    [string]$Ndk='D:\OpenHarmony\command-line-tools\sdk\default\openharmony\native',
    [switch]$PackageOnly,
    [string]$Workshop,
    [ValidateSet('debug','release')][string]$BuildMode='debug'
)
$ErrorActionPreference='Stop'
Push-Location $PSScriptRoot
$oldJava=$env:JAVA_HOME
$oldSdk=$env:DEVECO_SDK_HOME
$oldPath=$env:Path
try {
    $env:JAVA_HOME="$Studio\jbr"
    $env:DEVECO_SDK_HOME="$Studio\sdk"
    $env:Path="$env:JAVA_HOME\bin;$Studio\tools\hvigor\bin;$Studio\tools\node;$env:Path"
    $header = 'artwork/header.jpg'
    if (Test-Path -LiteralPath $header) {
        & "$env:JAVA_HOME/bin/java.exe" "-Djava.awt.headless=true" java/LauncherIcon.java $header AppScope/resources/base/media/app_icon.png
        if ($LASTEXITCODE) {throw 'Header icon crop failed'}
    }
    if (!$PackageOnly) {
        & ./prepare.ps1 -Jdk $env:JAVA_HOME -Workshop $Workshop
        & ./assets.ps1
        foreach ($arch in 'x86_64','arm64-v8a') {
            & ./native.ps1 -Arch $arch -Ndk $Ndk
        }
    }
    if (!(Select-String -Path work/gen/all.txt -SimpleMatch 'classes/com/stsvita/backend/RegentRuntime.c' -Quiet)) {
        throw 'Missing Regent runtime. Run the full build before packaging.'
    }
    $modRaw='entry/src/main/resources/rawfile/regent-0.1.34.bin'
    if (Test-Path $modRaw) { throw "Unexpected staged file: $modRaw" }
    Move-Item -LiteralPath work/regent/regent.bin -Destination $modRaw
    try {
        hvigorw assembleHap --mode module -p product=default -p module=entry@default -p "buildMode=$BuildMode" --daemon
        if ($LASTEXITCODE) {throw 'Hvigor build failed'}
    } finally {
        Move-Item -LiteralPath $modRaw -Destination work/regent/regent.bin
    }
} finally {
    $env:JAVA_HOME=$oldJava
    $env:DEVECO_SDK_HOME=$oldSdk
    $env:Path=$oldPath
    Pop-Location
}
