# Check the packaged ABIs and the recorded menu round trip without injecting input.
param([string]$Log, [switch]$Standalone, [switch]$Release)
$ErrorActionPreference='Stop'
Push-Location $PSScriptRoot
try {
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    if ($Release) { $Standalone=$true }
    $hap=if ($Release) {
        $version=(Get-Content AppScope/app.json5 -Raw | ConvertFrom-Json).app.versionName
        Get-Item "dist/SlayTheSpire-HarmonyOS-$version-release-unsigned.hap"
    } elseif ($Standalone) { Get-Item 'dist/SlayTheSpire-HarmonyOS-unsigned.hap' }
         else { Get-Item 'entry/build/default/outputs/default/entry-default-unsigned.hap' }
    $report=@("HAP SHA256 $((Get-FileHash $hap.FullName).Hash)", "HAP bytes $($hap.Length)")
    $z=[IO.Compression.ZipFile]::OpenRead($hap.FullName)
    try {
        $reader=[IO.StreamReader]::new($z.GetEntry('module.json').Open())
        try { $app=($reader.ReadToEnd() | ConvertFrom-Json).app } finally { $reader.Dispose() }
        if ($app.bundleName -ne 'org.local.slaythespire' -or $app.icon -ne '$media:app_icon') {throw 'Incorrect application identity'}
        $icon=$z.GetEntry('resources/base/media/app_icon.png').Open()
        try {
            if ((Get-FileHash -InputStream $icon -Algorithm SHA256).Hash -ne (Get-FileHash AppScope/resources/base/media/app_icon.png).Hash) {throw 'Launcher icon differs'}
        } finally { $icon.Dispose() }
        $expectedApp=(Get-Content AppScope/app.json5 -Raw | ConvertFrom-Json).app
        if ($app.versionCode -ne $expectedApp.versionCode -or $app.versionName -ne $expectedApp.versionName) {
            throw 'Version mismatch'
        }
        $report+="Bundle $($app.bundleName) $($app.versionName) ($($app.versionCode)), packaged icon matches app_icon.png"
        if ($z.Entries.FullName -match '\.jar$') {throw 'unexpected jar in HAP'}
        $regent=$z.GetEntry('resources/rawfile/regent-0.1.34.bin')
        if (!$regent) { throw 'Missing Regent resources' }
        $stream=$regent.Open()
        try {
            if ((Get-FileHash -InputStream $stream).Hash -ne (Get-FileHash work/regent/regent.bin).Hash) {
                throw 'Regent resource pack mismatch'
            }
        } finally { $stream.Dispose() }
        # Verify what the device installer consumes, including the cache key.
        $packReader=[IO.BinaryReader]::new([IO.File]::OpenRead("$PWD/work/regent/regent.bin"))
        try {
            if ([Text.Encoding]::ASCII.GetString($packReader.ReadBytes(4)) -cne 'RG01') { throw 'Bad Regent pack format' }
            $expectedCount=$packReader.ReadUInt32()
            $digest=$packReader.ReadBytes(32)
            $start=$packReader.BaseStream.Position
            $sha=[Security.Cryptography.SHA256]::Create()
            try { $actual=$sha.ComputeHash($packReader.BaseStream) } finally { $sha.Dispose() }
            if ([BitConverter]::ToString($actual) -ne [BitConverter]::ToString($digest)) { throw 'Stale Regent cache key' }
            $packReader.BaseStream.Position=$start
            if ($packReader.ReadUInt32() -ne 0x02340001) { throw 'Bad Regent payload header' }
            $names=[Collections.Generic.HashSet[string]]::new()
            while ($n=$packReader.ReadUInt32()) {
                $size=$packReader.ReadUInt32()
                $name=[Text.Encoding]::UTF8.GetString($packReader.ReadBytes($n))
                if (!$name.StartsWith('sts2_regent/') -or !$names.Add($name)) { throw "Invalid Regent resource $name" }
                $packReader.BaseStream.Position+=$size
            }
            if ($names.Count -ne $expectedCount -or $packReader.BaseStream.Position -ne $packReader.BaseStream.Length) {
                throw 'Incorrect Regent pack size or file count'
            }
            foreach ($part in 'blade','blade_glow','blade_shine','outline_mask','decoration','hilt','hilt_2','star_center','spike','spike_2','trail') {
                if (!$names.Contains("sts2_regent/images/blade/$part.png")) { throw "Missing BladeVfx texture $part" }
            }
            $report+="Regent cache key, $expectedCount resources and all eleven BladeVfx textures verified."
        } finally { $packReader.Dispose() }
        foreach ($abi in 'x86_64','arm64-v8a') {
            $lib=$z.GetEntry("libs/$abi/libslaythespire.so")
            if (!$lib) {throw "missing $abi native library"}
            $s=[IO.BinaryReader]::new($lib.Open())
            try {
                $magic=$s.ReadUInt32()
                $s.ReadBytes(14)|Out-Null
                $machine=$s.ReadUInt16()
            } finally { $s.Dispose() }
            $expected=if($abi -eq 'x86_64'){62}else{183}
            if ($magic -ne 0x464c457f -or $machine -ne $expected) {throw "wrong ELF $abi"}
            $native=Get-Item "entry/build/default/intermediates/stripped_native_libs/default/$abi/libslaythespire.so"
            $data=$lib.Open()
            try {
                if ((Get-FileHash -InputStream $data -Algorithm SHA256).Hash -ne (Get-FileHash $native.FullName).Hash) {
                    throw "Stale native library for $abi"
                }
            } finally { $data.Dispose() }
            $report+="$($lib.FullName) $($lib.Length) bytes, ELF machine $machine"
        }
        if ($Standalone) {
            $data=$z.GetEntry('resources/rawfile/desktop.bin').Open()
            try {
                if ((Get-FileHash -InputStream $data -Algorithm SHA256).Hash -ne (Get-FileHash work/desktop.bin).Hash) {
                    throw 'Embedded resource pack mismatch'
                }
            } finally { $data.Dispose() }
            $report+='Embedded resource pack and both native libraries match the local build.'
        }
    } finally { $z.Dispose() }
    $all=Get-Content work/gen/all.txt
    foreach ($cls in 'core/CardCrawlGame','screens/mainMenu/MainMenuScreen') {
        if ($all -cnotcontains "classes/com/megacrit/cardcrawl/$cls.c") {throw "Missing $cls"}
    }
    if (!(Select-String -Path work/aot.log -Pattern '^transpile OK' -Quiet)) {throw 'AOT failed'}
    $report+="TeaVM C inputs $($all.Count), com/megacrit entries $(($all -match '^classes/com/megacrit/').Count)"
    $pack=Get-Item work/desktop.bin
    $hash=(Get-FileHash $pack.FullName).Hash
    if ($hash -ne 'A9E35C25678CF3BB7B0F139668F51A61840E4151A195C6851F14F69CB4638CC7') {throw 'Unexpected resource pack'}
    $report+="Resource pack $($pack.Length) bytes SHA256 $hash"
    foreach ($src in 'com/stsvita/VitaLauncher','com/megacrit/cardcrawl/core/DisplayConfig') {
        $code=Get-Content "work/gen/classes/$src.c" -Raw
        if (!$code.Contains('sts_width()') -or !$code.Contains('sts_height()')) {throw "Missing native dimensions in $src"}
    }
    $policy=Get-Content "work/gen/classes/com/stsvita/backend/HarmonyTouch.c" -Raw
    foreach ($flag in 'Settings_isTouchScreen','GameCursor_hidden','sts_cancelled()', 'AbstractPlayer_releaseCard', 'cardsPlayedThisCombat') {
        if (!$policy.Contains($flag)) {throw "Missing mobile hook: $flag"}
    }
    if ($policy -match 'Settings_(isTouchScreen|TOUCHSCREEN_ENABLED) = INT32_C') {throw 'Touch preference overwritten'}
    if (!(Select-String -Path work/gen/classes/com/megacrit/cardcrawl/helpers/input/InputHelper.c -Pattern 'HarmonyTouch_afterPoll' -Quiet)) {throw 'Missing cancel handler'}
    $report+='AOT display, touch preference and combat hook checks passed.'
    $popup=Get-Content 'work/gen/classes/com/megacrit/cardcrawl/screens/SingleCardViewPopup.c' -Raw
    $start=$popup.IndexOf('SingleCardViewPopup_update(')
    if ($start -lt 0) { throw 'Missing card preview update' }
    $toggle=$popup.IndexOf('fld_upgradeHb',$start)
    $dismiss=$popup.IndexOf('SingleCardViewPopup_updateInput(',$start)
    if ($toggle -lt 0 -or $dismiss -le $toggle) { throw 'Upgrade toggle must update before popup dismissal' }
    if (!$popup.Contains('CustomCard_getPortraitImage') -or
            $popup -notmatch '\.instance = [^\r\n]+fld_card\)') {
        throw 'Missing Regent portrait or card preview metadata'
    }
    $card=Get-Content 'work/gen/classes/sts2regent/cards/RegentCard.c' -Raw
    foreach ($renderer in $card,$popup) {
        if (!$renderer.Contains('RegentRuntime_orb(INT32_C(1))')) { throw 'Missing Regent star renderer' }
    }
    $report+='Regent card and preview star renderers present.'
    $report+='AOT card preview touch order checked.'
    $menu=Get-Content 'work/gen/classes/com/megacrit/cardcrawl/screens/mainMenu/MainMenuScreen.c' -Raw
    foreach ($symbol in 'ModMenu_Entry_Cls','ModMenu_render') {
        if (!$menu.Contains($symbol)) { throw "Missing Mods menu hook: $symbol" }
    }
    # TeaVM may inline poll into MainMenuScreen or emit it in ModMenu.
    if ($menu.Contains('ModMenu_poll(')) {
        $menu+=Get-Content 'work/gen/classes/com/stsvita/backend/ModMenu.c' -Raw
    }
    foreach ($symbol in 'ModMenu_clicked','sts_request_restart()') {
        if (!$menu.Contains($symbol)) { throw "Missing Mods menu hook: $symbol" }
    }
    $game=Get-Content 'work/gen/classes/com/megacrit/cardcrawl/core/CardCrawlGame.c' -Raw
    $recover=$game.IndexOf('ModMenu_applyRecovery()')
    if ($recover -lt 0 -or !$game.Contains('sts_game_failed()') -or
        $game.IndexOf('RegentRuntime_start()') -le $recover) {
        throw 'Missing crash recovery or incorrect mod initialization order'
    }
    $history=Get-Content 'work/gen/classes/com/megacrit/cardcrawl/screens/runHistory/RunHistoryScreen.c' -Raw
    if (!$history.Contains('HistoryDate_label(')) { throw 'Missing history date conversion' }
    $report+='AOT crash recovery, restart and run history hooks present.'
    if (!(Select-String -Path work/gen/classes/com/stsvita/backend/RoomRestart.c -Pattern 'ModSelection_restartEnabled' -Quiet)) {
        throw 'Missing restart preference check'
    }
    $report+='AOT Mods menu and room restart preference hooks present.'
    if (!$Log) {
        $report+='Package checks only. Runtime not verified.'
        $report | Set-Content results/build.txt -Encoding utf8
        $report
        return
    }
    $lines=Get-Content $Log -Raw
    $screen=[regex]::Match($lines,'Surface (\d+) x (\d+)')
    if (!$screen.Success) {throw 'Missing surface dimensions'}
    $w=$screen.Groups[1].Value
    $h=$screen.Groups[2].Value
    foreach ($test in "EGL size $w x $h","CardCrawlGame.create OK touch=(true|false) cursorHidden=(true|false) ${w}x$h",'OHAudio start rc=0','nonzero music=[1-9]\d* sfx=[1-9]\d*',
             'frame=600 glError=0','(?s)MainMenuScreen=MAIN_MENU.*MainMenuScreen=PANEL_MENU.*MainMenuScreen=CHAR_SELECT.*MainMenuScreen=MAIN_MENU') {
        if ($lines -notmatch $test) {throw "Missing evidence for $test"}
    }
    if ($lines -match 'Game error|glError=[1-9a-f]|ERROR AsyncSaver|Exception|OPEN-FAILED|newSound FAILED') {
        throw "Unexpected errors in $Log"
    }
    $report+='Recorded main menu round trip, GL samples and audio output checks passed.'
    $report | Set-Content results/build.txt -Encoding utf8
    $report
} finally {Pop-Location}
