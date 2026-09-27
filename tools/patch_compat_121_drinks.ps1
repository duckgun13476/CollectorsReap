param(
    [string]$BaseJar = (Join-Path $PSScriptRoot '..\build\libs\collectorsreap-1.21.1-1.5.7.jar'),
    [string]$OutputJar = (Join-Path $PSScriptRoot '..\build\libs\collectorsreap-1.21.1-1.5.8.jar'),
    [string]$RuntimeRoot = (Join-Path $PSScriptRoot '..\build\neoforge-runtime')
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

if (-not (Test-Path -LiteralPath $BaseJar)) {
    throw "Baseline jar not found: $BaseJar"
}

$baseFullPath = [IO.Path]::GetFullPath($BaseJar)
$outputFullPath = [IO.Path]::GetFullPath($OutputJar)
$buildRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..\build'))
$stagingFullPath = [IO.Path]::GetFullPath((Join-Path $buildRoot 'compat-121-resource-staging'))
if (-not $stagingFullPath.StartsWith($buildRoot, [StringComparison]::OrdinalIgnoreCase)) {
    throw "Refusing unexpected staging path: $stagingFullPath"
}
if ($baseFullPath -eq $outputFullPath) {
    throw 'BaseJar and OutputJar must be different files.'
}

if (Test-Path -LiteralPath $stagingFullPath) {
    Remove-Item -LiteralPath $stagingFullPath -Recurse -Force
}
if (Test-Path -LiteralPath $outputFullPath) {
    Remove-Item -LiteralPath $outputFullPath -Force
}
New-Item -ItemType Directory -Path $stagingFullPath | Out-Null
New-Item -ItemType Directory -Path ([IO.Path]::GetDirectoryName($outputFullPath)) -Force | Out-Null

Push-Location $stagingFullPath
try {
    & jar xf $baseFullPath
    if ($LASTEXITCODE -ne 0) { throw 'Could not extract the baseline jar.' }
}
finally {
    Pop-Location
}

function Write-Json([string]$Path, [object]$Value) {
    $Value | ConvertTo-Json -Depth 64 | Set-Content -LiteralPath $Path -Encoding utf8NoBOM
}

function Copy-Tree([string]$Source, [string]$Destination) {
    if (-not (Test-Path -LiteralPath $Source)) { return }
    Get-ChildItem -LiteralPath $Source -Recurse -File | ForEach-Object {
        $relative = $_.FullName.Substring($Source.Length).TrimStart('\')
        $target = Join-Path $Destination $relative
        New-Item -ItemType Directory -Path ([IO.Path]::GetDirectoryName($target)) -Force | Out-Null
        Copy-Item -LiteralPath $_.FullName -Destination $target -Force
    }
}

function Move-LegacyDataDirectory([string]$LegacyName, [string]$CurrentName) {
    $dataRoot = Join-Path $stagingFullPath 'data'
    Get-ChildItem -LiteralPath $dataRoot -Directory | ForEach-Object {
        $legacy = Join-Path $_.FullName $LegacyName
        if (-not (Test-Path -LiteralPath $legacy)) { return }
        $current = Join-Path $_.FullName $CurrentName
        Copy-Tree $legacy $current
        Remove-Item -LiteralPath $legacy -Recurse -Force
    }
}

function Convert-TagId([string]$Value) {
    $prefix = ''
    $raw = $Value
    if ($raw.StartsWith('#', [StringComparison]::Ordinal)) {
        $prefix = '#'
        $raw = $raw.Substring(1)
    }
    if ($raw -eq 'forge:sand/red') { return $prefix + 'c:sands/red' }
    if ($raw -eq 'forge:gravel') { return $prefix + 'c:gravels' }
    if ($Value.StartsWith('#forge:', [StringComparison]::Ordinal)) {
        return '#c:' + $Value.Substring(7)
    }
    if ($Value.StartsWith('forge:', [StringComparison]::Ordinal)) {
        $path = $Value.Substring(6)
        if ($path -eq 'tools/knives') { return 'c:tools/knife' }
        return 'c:' + $path
    }
    return $Value
}

function Convert-Condition([hashtable]$Condition) {
    if ($Condition.type -eq 'woodworks:config') {
        return $null
    }
    $result = [ordered]@{}
    foreach ($key in $Condition.Keys) {
        $value = $Condition[$key]
        if ($key -eq 'type' -and $value -is [string] -and $value.StartsWith('forge:', [StringComparison]::Ordinal)) {
            $result[$key] = 'neoforge:' + $value.Substring(6)
        }
        elseif ($value -is [hashtable]) {
            $result[$key] = Convert-Condition $value
        }
        elseif ($value -is [System.Collections.IList]) {
            $result[$key] = @($value | ForEach-Object {
                if ($_ -is [hashtable]) { Convert-Condition $_ } else { $_ }
            } | Where-Object { $null -ne $_ })
        }
        elseif ($key -eq 'tag' -and $value -is [string]) {
            $result[$key] = Convert-TagId $value
        }
        else {
            $result[$key] = $value
        }
    }
    return $result
}

function Convert-TagReferences([object]$Node) {
    if ($null -eq $Node) { return $null }
    if ($Node -is [hashtable]) {
        foreach ($key in @($Node.Keys)) {
            $value = $Node[$key]
            if ($key -eq 'type' -and $value -is [string] -and
                $value.StartsWith('forge:', [StringComparison]::Ordinal)) {
                $Node[$key] = 'neoforge:' + $value.Substring(6)
            }
            elseif ($value -is [string] -and
                ($value.StartsWith('#forge:', [StringComparison]::Ordinal) -or
                 (($key -eq 'tag' -or $key -eq 'id') -and
                  $value.StartsWith('forge:', [StringComparison]::Ordinal)))) {
                $Node[$key] = Convert-TagId $value
            }
            else {
                $Node[$key] = Convert-TagReferences $value
            }
        }
        return $Node
    }
    if ($Node -is [System.Collections.IList]) {
        for ($i = 0; $i -lt $Node.Count; $i++) {
            if ($Node[$i] -is [string] -and
                ($Node[$i].StartsWith('#forge:', [StringComparison]::Ordinal) -or
                 $Node[$i].StartsWith('forge:', [StringComparison]::Ordinal))) {
                $Node[$i] = Convert-TagId $Node[$i]
            }
            else {
                $Node[$i] = Convert-TagReferences $Node[$i]
            }
        }
        # PowerShell enumerates function output by default. Without NoEnumerate,
        # singleton JSON arrays become objects and empty arrays become null.
        Write-Output -NoEnumerate $Node
        return
    }
    return $Node
}

function Convert-ItemResult([object]$Result) {
    if ($Result -is [string]) {
        return [ordered]@{ id = $Result }
    }
    if ($Result -is [hashtable] -and $Result.ContainsKey('item') -and $Result.item -is [string]) {
        $Result.id = $Result.item
        $Result.Remove('item')
    }
    return $Result
}

function Convert-Recipe([hashtable]$Recipe) {
    $Recipe = Convert-TagReferences $Recipe
    $type = [string]$Recipe.type

    if ($type -in @('minecraft:crafting_shaped', 'minecraft:crafting_shapeless')) {
        $Recipe.result = Convert-ItemResult $Recipe.result
    }
    elseif ($type -in @('minecraft:smelting', 'minecraft:smoking', 'minecraft:campfire_cooking')) {
        $Recipe.result = Convert-ItemResult $Recipe.result
        if ($Recipe.ContainsKey('cookingtime')) {
            $Recipe.cookingtime = [int]$Recipe.cookingtime
        }
    }
    elseif ($type -eq 'minecraft:stonecutting') {
        $result = Convert-ItemResult $Recipe.result
        if ($Recipe.ContainsKey('count')) {
            $result.count = [int]$Recipe.count
            $Recipe.Remove('count')
        }
        $Recipe.result = $result
    }
    elseif ($type -eq 'farmersdelight:cooking') {
        $Recipe.result = Convert-ItemResult $Recipe.result
        if ($Recipe.ContainsKey('container') -and $Recipe.container -is [hashtable]) {
            $Recipe.container = Convert-ItemResult $Recipe.container
        }
    }
    elseif ($type -eq 'farmersdelight:cutting') {
        $convertedResults = @()
        foreach ($result in @($Recipe.result)) {
            if ($result -is [hashtable] -and $result.ContainsKey('item') -and $result.item -is [string]) {
                $stack = [ordered]@{ id = $result.item }
                if ($result.ContainsKey('count')) { $stack.count = [int]$result.count }
                $entry = [ordered]@{ item = $stack }
                if ($result.ContainsKey('chance')) { $entry.chance = $result.chance }
                $convertedResults += $entry
            }
            else {
                $convertedResults += $result
            }
        }
        $Recipe.result = $convertedResults
        if ($Recipe.tool -is [hashtable]) {
            $tool = Convert-TagReferences $Recipe.tool
            if ($tool.ContainsKey('type') -and $tool.type -eq 'farmersdelight:tool_action' -and
                $tool.ContainsKey('action') -and $tool.action -eq 'axe_dig') {
                $Recipe.tool = @(
                    [ordered]@{ type = 'farmersdelight:item_ability'; action = 'axe_strip' },
                    [ordered]@{ tag = 'minecraft:axes' }
                )
            }
            else {
                $Recipe.tool = @(
                    [ordered]@{ type = 'farmersdelight:item_ability'; action = 'knife_dig' },
                    $tool
                )
            }
        }
        elseif ($Recipe.tool -is [System.Collections.IList]) {
            $oldAxeAction = @($Recipe.tool | Where-Object {
                $_ -is [hashtable] -and $_.type -eq 'farmersdelight:tool_action' -and $_.action -eq 'axe_dig'
            }).Count -gt 0
            if ($oldAxeAction) {
                $Recipe.tool = @(
                    [ordered]@{ type = 'farmersdelight:item_ability'; action = 'axe_strip' },
                    [ordered]@{ tag = 'minecraft:axes' }
                )
            }
        }
    }
    elseif ($type.StartsWith('create:', [StringComparison]::Ordinal)) {
        if ($Recipe.ContainsKey('heatRequirement')) {
            $Recipe.heat_requirement = $Recipe.heatRequirement
            $Recipe.Remove('heatRequirement')
        }
        if ($Recipe.ContainsKey('ingredients') -and $Recipe.ingredients -isnot [System.Collections.IList]) {
            $Recipe.ingredients = @($Recipe.ingredients)
        }
        if ($Recipe.ContainsKey('ingredients')) {
            foreach ($ingredient in @($Recipe.ingredients)) {
                if ($ingredient -is [hashtable] -and $ingredient.ContainsKey('fluid')) {
                    $ingredient.type = 'neoforge:single'
                    $ingredient.Remove('nbt')
                }
            }
        }
        if ($Recipe.ContainsKey('results')) {
            if ($Recipe.results -isnot [System.Collections.IList]) {
                $Recipe.results = @($Recipe.results)
            }
            foreach ($result in @($Recipe.results)) {
                if ($result -isnot [hashtable]) { continue }
                if ($result.ContainsKey('item')) {
                    $result.id = $result.item
                    $result.Remove('item')
                }
                elseif ($result.ContainsKey('fluid')) {
                    $result.id = $result.fluid
                    $result.Remove('fluid')
                }
                $result.Remove('nbt')
            }
        }
    }
    elseif ($type -eq 'brewinandchewin:fermenting' -and $Recipe.ContainsKey('basefluid')) {
        $base = $Recipe.basefluid
        $Recipe.base_fluid = [ordered]@{
            amount = [int]$base.count
            ingredient = [ordered]@{ id = [string]$base.fluid }
            unit = 'millibuckets'
        }
        $Recipe.Remove('basefluid')
        $oldResult = $Recipe.result
        $Recipe.result = [ordered]@{
            amount = [int]$oldResult.count
            id = [string]$oldResult.fluid
        }
        $Recipe.unit = 'millibuckets'
        $Recipe.Remove('recipe_book_tab')
        $Recipe.Remove('temperature')
    }

    # Local 1.21 compatibility variants use Tsuki and Mystia ingredients. Keep
    # the jar optional-safe when either integration mod is absent.
    $serialized = $Recipe | ConvertTo-Json -Depth 64 -Compress
    foreach ($modId in @('tsuki', 'mystias_izakaya')) {
        if ($serialized.Contains('"' + $modId + ':', [StringComparison]::Ordinal)) {
            $conditions = @($Recipe['neoforge:conditions'] | Where-Object { $null -ne $_ })
            if (-not ($conditions | Where-Object {
                $_ -is [hashtable] -and $_.ContainsKey('type') -and $_.type -eq 'neoforge:mod_loaded' -and
                $_.ContainsKey('modid') -and $_.modid -eq $modId
            })) {
                $Recipe['neoforge:conditions'] = @($conditions + [ordered]@{
                    type = 'neoforge:mod_loaded'
                    modid = $modId
                })
            }
        }
    }

    return $Recipe
}

Move-LegacyDataDirectory 'recipes' 'recipe'
Move-LegacyDataDirectory 'advancements' 'advancement'
Move-LegacyDataDirectory 'loot_tables' 'loot_table'

# Forge biome modifiers moved from the forge data folder and serializer
# namespace to neoforge in 1.21.
$dataRoot = Join-Path $stagingFullPath 'data'
Get-ChildItem -LiteralPath $dataRoot -Directory | ForEach-Object {
    $legacy = Join-Path $_.FullName 'forge\biome_modifier'
    if (-not (Test-Path -LiteralPath $legacy)) { return }
    $current = Join-Path $_.FullName 'neoforge\biome_modifier'
    Copy-Tree $legacy $current
    Remove-Item -LiteralPath $legacy -Recurse -Force
}

# Forge's old common tag namespace became c in NeoForge 1.21.
$forgeTagRoot = Join-Path $stagingFullPath 'data\forge\tags'
$commonTagRoot = Join-Path $stagingFullPath 'data\c\tags'
if (Test-Path -LiteralPath $forgeTagRoot) {
    Copy-Tree $forgeTagRoot $commonTagRoot
    Remove-Item -LiteralPath $forgeTagRoot -Recurse -Force
}

$recipeFiles = Get-ChildItem -LiteralPath (Join-Path $stagingFullPath 'data') -Recurse -Filter *.json |
    Where-Object { $_.FullName.Substring((Join-Path $stagingFullPath 'data').Length + 1) -match '^[^\\]+\\recipe\\' }

$recipeCount = 0
$variantCount = 0
foreach ($file in $recipeFiles) {
    $json = Get-Content -LiteralPath $file.FullName -Raw | ConvertFrom-Json -AsHashtable
    if ($json.type -eq 'forge:conditional') {
        $variants = @($json.recipes)
        for ($i = 0; $i -lt $variants.Count; $i++) {
            $recipe = Convert-Recipe $variants[$i].recipe
            $recipeConditions = @($variants[$i].conditions | ForEach-Object { Convert-Condition $_ } | Where-Object { $null -ne $_ })
            $existingConditions = @($recipe['neoforge:conditions'] | Where-Object { $null -ne $_ })
            $recipe['neoforge:conditions'] = @($recipeConditions + $existingConditions)
            if ($i -eq 0) {
                $target = $file.FullName
            }
            else {
                $target = Join-Path $file.DirectoryName ($file.BaseName + "__variant_$($i + 1).json")
                $variantCount++
            }
            Write-Json $target $recipe
            $recipeCount++
        }
    }
    else {
        Write-Json $file.FullName (Convert-Recipe $json)
        $recipeCount++
    }
}

# Old Forge conditional advancements used an advancements wrapper. NeoForge
# 1.21 loads a normal advancement object with root neoforge:conditions.
$advancementFiles = Get-ChildItem -LiteralPath (Join-Path $stagingFullPath 'data') -Recurse -Filter *.json |
    Where-Object { $_.FullName.Substring((Join-Path $stagingFullPath 'data').Length + 1) -match '^[^\\]+\\advancement\\' }
foreach ($file in $advancementFiles) {
    $json = Get-Content -LiteralPath $file.FullName -Raw | ConvertFrom-Json -AsHashtable
    if ($json.ContainsKey('advancements')) {
        $entries = @($json.advancements)
        if ($entries.Count -ne 1) {
            throw "Unsupported conditional advancement variant count in $($file.FullName): $($entries.Count)"
        }
        $entry = $entries[0]
        if ($entry -isnot [hashtable] -or -not $entry.ContainsKey('advancement')) {
            # Upstream crab_noodles contains only a condition wrapper and no
            # advancement body. Keeping it would make the whole resource fail.
            Remove-Item -LiteralPath $file.FullName -Force
            continue
        }
        $advancement = $entry.advancement
        $advancement['neoforge:conditions'] = @($entry.conditions | ForEach-Object { Convert-Condition $_ } | Where-Object { $null -ne $_ })
        Write-Json $file.FullName (Convert-TagReferences $advancement)
    }
}

# Rewrite tag references in all remaining JSON resources, including tags and loot tables.
Get-ChildItem -LiteralPath (Join-Path $stagingFullPath 'data') -Recurse -Filter *.json | ForEach-Object {
    if ($_.FullName -match '[\\/]recipe[\\/]') { return }
    try {
        $json = Get-Content -LiteralPath $_.FullName -Raw | ConvertFrom-Json -AsHashtable
        Write-Json $_.FullName (Convert-TagReferences $json)
    }
    catch {
        throw "Could not migrate JSON resource $($_.FullName): $($_.Exception.Message)"
    }
}

# Finish the two block-loot schema changes exposed when the legacy loot_tables
# directory becomes active under its 1.21 singular name.
$beehiveLootPath = Join-Path $stagingFullPath 'data\collectorsreap\loot_table\blocks\lucuma_beehive.json'
if (Test-Path -LiteralPath $beehiveLootPath) {
    $loot = Get-Content -LiteralPath $beehiveLootPath -Raw | ConvertFrom-Json -AsHashtable
    foreach ($pool in @($loot.pools)) {
        foreach ($entry in @($pool.entries)) {
            foreach ($child in @($entry.children)) {
                if ($child -isnot [hashtable] -or -not $child.ContainsKey('functions')) { continue }
                $functions = @($child.functions)
                for ($i = 0; $i -lt $functions.Count; $i++) {
                    if ($functions[$i].function -eq 'minecraft:copy_nbt') {
                        $functions[$i] = [ordered]@{
                            function = 'minecraft:copy_components'
                            include = @('minecraft:bees')
                            source = 'block_entity'
                        }
                    }
                }
                $child.functions = $functions
            }
        }
    }
    Write-Json $beehiveLootPath $loot
}

$dragonFruitLootPath = Join-Path $stagingFullPath 'data\collectorsreap\loot_table\blocks\pink_dragon_fruits.json'
if (Test-Path -LiteralPath $dragonFruitLootPath) {
    $loot = Get-Content -LiteralPath $dragonFruitLootPath -Raw | ConvertFrom-Json -AsHashtable
    foreach ($pool in @($loot.pools)) {
        foreach ($condition in @($pool.conditions)) {
            if ($condition.condition -eq 'minecraft:block_state_property' -and $condition.properties -is [hashtable]) {
                foreach ($property in @($condition.properties.Keys)) {
                    if ($condition.properties[$property] -is [bool]) {
                        $condition.properties[$property] = $condition.properties[$property].ToString().ToLowerInvariant()
                    }
                }
            }
        }
    }
    Write-Json $dragonFruitLootPath $loot
}

$modsToml = Join-Path $stagingFullPath 'META-INF\neoforge.mods.toml'
$toml = Get-Content -LiteralPath $modsToml -Raw
$toml = $toml -replace 'version="1\.21\.1-1\.5\.7"', 'version="1.21.1-1.5.8"'
Set-Content -LiteralPath $modsToml -Value $toml -Encoding utf8NoBOM

# The 1.21 binary already contains a MapCodec-based EnabledCondition, but the
# old Forge serializer registration was lost during migration. Compile a tiny
# MOD-bus subscriber into the final jar so conditioned recipes remain governed
# by the existing Collector's Reap item toggles.
$patchSource = Join-Path $PSScriptRoot 'patch-src\net\brdle\collectorsreap\common\event\RecipeConditionRegistration.java'
$neoForgeJar = Join-Path $RuntimeRoot 'libraries\net\neoforged\neoforge\21.1.228\neoforge-21.1.228-universal.jar'
$loaderJar = Join-Path $RuntimeRoot 'libraries\net\neoforged\fancymodloader\loader\4.0.42\loader-4.0.42.jar'
$eventBusJar = Join-Path $RuntimeRoot 'libraries\net\neoforged\bus\8.0.5\bus-8.0.5.jar'
$serverJar = Join-Path $RuntimeRoot 'libraries\net\minecraft\server\1.21.1-20240808.144430\server-1.21.1-20240808.144430-srg.jar'
$dfuJar = Join-Path $RuntimeRoot 'libraries\com\mojang\datafixerupper\8.0.16\datafixerupper-8.0.16.jar'
$compileInputs = @($patchSource, $neoForgeJar, $loaderJar, $eventBusJar, $serverJar, $dfuJar)
foreach ($inputPath in $compileInputs) {
    if (-not (Test-Path -LiteralPath $inputPath)) {
        throw "Condition registration compile input not found: $inputPath"
    }
}
$compileClasspath = @($baseFullPath, $neoForgeJar, $loaderJar, $eventBusJar, $serverJar, $dfuJar) -join ';'
& javac --release 21 -encoding UTF-8 -cp $compileClasspath -d $stagingFullPath $patchSource
if ($LASTEXITCODE -ne 0) { throw 'Could not compile the NeoForge condition registration patch.' }

Push-Location $stagingFullPath
try {
    & jar --create --file $outputFullPath --no-manifest -C $stagingFullPath .
    if ($LASTEXITCODE -ne 0) { throw 'Could not create the patched jar.' }
}
finally {
    Pop-Location
}

Write-Output "Migrated recipes: $recipeCount (additional variants: $variantCount)"
Write-Output "Patched jar: $outputFullPath"
