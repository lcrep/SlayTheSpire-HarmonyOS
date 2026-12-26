param(
    [string]$Jdk='D:\OpenHarmony\DevEco Studio\jbr',
    [string]$DesktopJar='../Slay.the.Spire1-v2.3.4/desktop-1.0.jar',
    [string]$Asm
)
$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
try {
    if (!$Asm) { $Asm=& ./scripts/restore-deps.ps1 -PrintClasspath }
    . ./mods/catalog.ps1
    $out="$PWD/work/mods-check"
    [IO.Directory]::CreateDirectory($out) | Out-Null
    Write-ModCatalog "$out/ModCatalog.java"
    # This check can also run on a machine without the TeaVM backend.
    'package com.stsvita.backend; public class VitaNatives { public static int restarts; public static void requestRestart(){restarts++;} public static void gameFailed(){} public static void log(String s) {} }' |
        Set-Content -LiteralPath "$out/VitaNatives.java" -Encoding Ascii
    & "$Jdk/bin/javac.exe" --release 17 -proc:none -encoding UTF-8 -cp "$Asm;$DesktopJar" -d $out `
        "$out/VitaNatives.java" "$out/ModCatalog.java" java/ModSelection.java java/ModMenu.java `
        java/RoomRestart.java java/MobileLayout.java java/HistoryDate.java tests/ModsTest.java
    if ($LASTEXITCODE) { throw 'Mods source compilation failed' }
    & "$Jdk/bin/java.exe" -cp "$out;$Asm" MobileLayout $DesktopJar $out
    if ($LASTEXITCODE) { throw 'Menu patch failed' }
    # Desktop log4j writes sendToDevs relative to the working directory.
    $desktop=(Get-Item -LiteralPath $DesktopJar).FullName
    $libraries=($Asm.Split(';') | ForEach-Object {
        $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($_)
    }) -join ';'
    $java=(Get-Item -LiteralPath "$Jdk/bin/java.exe").FullName
    Push-Location $out
    try {
        & $java -cp "$out;$libraries" ModsTest $out $desktop
        if ($LASTEXITCODE) { throw 'Mods tests failed' }
        & $java "-Drestart.classes=$out" "-Drestart.desktop=$desktop" -cp $libraries "$PSScriptRoot/RestartTest.java"
        if ($LASTEXITCODE) { throw 'Desktop restart tests failed' }
    } finally { Pop-Location }
} finally { Pop-Location }
