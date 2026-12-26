param([string]$Ndk='D:\OpenHarmony\command-line-tools\sdk\default\openharmony\native',
      [string]$Jdk='D:\OpenHarmony\DevEco Studio\jbr')
$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
try {
    [IO.Directory]::CreateDirectory("$PWD/work") | Out-Null
    $bin="$Ndk/llvm/bin"
    & "$bin/clang.exe" --target=x86_64-pc-windows-msvc -O2 -ffreestanding -fno-stack-protector -c tests/touch.c -o work/touch.obj
    if ($LASTEXITCODE) { throw "Touch test compilation failed" }
    & "$bin/lld-link.exe" /nodefaultlib /entry:main /subsystem:console work/touch.obj /out:work/touch.exe
    if ($LASTEXITCODE) { throw "Touch test linking failed" }
    & ./work/touch.exe
    if ($LASTEXITCODE) { throw "Touch test failed at line $LASTEXITCODE" }
    "PASS: coordinates, edge ordering, multitouch ownership, drag coalescing, release, cancellation, ring wrap and overflow"
    "PASS: music buffer wrap, capacity, underrun, loop, rewind and completion"
    $java="$Jdk/bin/java.exe"
    if (Test-Path 'work/classes/com/megacrit/cardcrawl/ui/panels/RenamePopup.class') {
        $deps=& ./scripts/restore-deps.ps1 -PrintClasspath
        & ./tests/mods.ps1 -Jdk $Jdk -Asm $deps
        & $java -cp $deps tests/PopupTest.java
        if ($LASTEXITCODE) { throw "Popup, input or audio tests failed" }
        & $java -cp $deps tests/CornerTest.java
        if ($LASTEXITCODE) { throw "Corner layout tests failed" }
        # Test the current sources even when the last native build predates them.
        $check='work/restart-check'
        $jar='../Slay.the.Spire1-v2.3.4/desktop-1.0.jar'
        $javac=Join-Path (Split-Path $java) 'javac.exe'
        & $javac --release 17 -proc:none -encoding UTF-8 -cp "work/classes;$jar;$deps" -d $check java/MobileLayout.java java/RoomRestart.java java/ModSelection.java java/ModMenu.java work/mods-check/ModCatalog.java
        if ($LASTEXITCODE) { throw "Restart source compilation failed" }
        & $java -cp "$check;$deps" MobileLayout $jar $check
        if ($LASTEXITCODE) { throw "Restart hook installation failed" }
        & $java "-Drestart.classes=$check" -cp $deps tests/RestartTest.java
        if ($LASTEXITCODE) { throw "Room restart tests failed" }
    } else {
        Write-Warning 'Run prepare.ps1 before the name popup tests.'
    }
} finally { Pop-Location }
