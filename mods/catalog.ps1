function Get-ModCatalog {
    $items=Get-Content -LiteralPath "$PSScriptRoot/catalog.json" -Encoding UTF8 -Raw | ConvertFrom-Json
    $seen=@{}
    foreach ($item in $items) {
        $file=if ($item.file) { $item.file } else { $item.workshopFile }
        if ($item.id -cnotmatch '^[a-z0-9_]+$' -or $seen.ContainsKey($item.id) -or
            ($file -and ($file -cnotmatch '^[A-Za-z0-9_-]+\.jar$' -or
                              $item.workshopId -notmatch '^[0-9]+$'))) { throw "Invalid mod entry $($item.id)" }
        foreach ($dep in $item.requires) {
            if (!$seen.ContainsKey($dep)) { throw "List $dep before $($item.id)" }
        }
        $seen[$item.id]=$true
        $item
    }
}

# The device has no Workshop or JVM. Compile the same catalog into the TeaVM backend.
function Write-ModCatalog([string]$Destination) {
    $rows=foreach ($mod in Get-ModCatalog) {
        if ($mod.dependencyOnly) { continue }
        $values=@($mod.id, $mod.name, $mod.version, $mod.description)
        $argsList=($values | ForEach-Object { ConvertTo-Json -InputObject $_ -Compress }) -join ', '
        "        new ModSelection.Mod($argsList),"
    }
    $src=@(
        'package com.stsvita.backend;'
        'final class ModCatalog {'
        '    static final ModSelection.Mod[] ITEMS = {'
        $rows
        '    };'
        '}'
    )
    [IO.File]::WriteAllLines($Destination,$src,[Text.UTF8Encoding]::new($false))
}
