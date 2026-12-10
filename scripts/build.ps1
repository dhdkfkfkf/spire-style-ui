# Builds mod/spire-style.jar against the installed game + ModTheSpire/BaseMod/StSLib.
param(
    [string]$Jdk = 'C:\Users\10797\.jdks\jdk8u512-b09',
    [string]$GameDir = 'D:\Steam\steamapps\common\SlayTheSpire',
    [string]$WorkshopDir = 'D:\Steam\steamapps\workshop\content\646570',
    [switch]$EmbedTheme = $true,
    [string]$ThemeDir = ''
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$runStamp = "$PID-" + (Get-Date).ToUniversalTime().ToString('yyyyMMdd-HHmmss')
$runDir = Join-Path $root ("build\runs\build-" + $runStamp)
$classesDir = Join-Path $runDir 'classes'
New-Item -ItemType Directory -Force -Path $classesDir | Out-Null

$cp = @(
    (Join-Path $GameDir 'desktop-1.0.jar'),
    (Join-Path $WorkshopDir '1605060445\ModTheSpire.jar'),
    (Join-Path $WorkshopDir '1605833019\BaseMod.jar'),
    (Join-Path $WorkshopDir '1609158507\StSLib.jar')
) -join ';'

$sources = Get-ChildItem -Recurse -Path (Join-Path $root 'src\main\java') -Filter *.java
& (Join-Path $Jdk 'bin\javac.exe') -encoding UTF-8 -source 1.8 -target 1.8 `
    -cp $cp -d $classesDir @($sources.FullName)
if ($LASTEXITCODE -ne 0) {
    throw "javac failed with exit code $LASTEXITCODE"
}

Copy-Item -Recurse -Force (Join-Path $root 'src\main\resources\*') $classesDir
New-Item -ItemType Directory -Force -Path (Join-Path $root 'mod') | Out-Null

$jarName = 'spire-style.jar'
if ($EmbedTheme) {
    if ([string]::IsNullOrWhiteSpace($ThemeDir)) {
        $ThemeDir = Join-Path $root 'spire-style-theme'
    }
    if (-not (Test-Path (Join-Path $ThemeDir 'images\ui\topPanel\bar.png'))) {
        throw "ThemeDir does not contain images/ui/topPanel/bar.png: $ThemeDir"
    }
    $embeddedDir = Join-Path $classesDir 'spire-style-theme'
    New-Item -ItemType Directory -Force -Path $embeddedDir | Out-Null
    Copy-Item -Recurse -Force (Join-Path $ThemeDir '*') $embeddedDir
    $files = Get-ChildItem -Recurse -File -Path $embeddedDir |
        ForEach-Object { $_.FullName.Substring($embeddedDir.Length + 1).Replace('\', '/') } |
        Where-Object { $_ -ne 'theme-manifest.txt' }
    $files | Set-Content -Encoding ASCII (Join-Path $embeddedDir 'theme-manifest.txt')
}

& (Join-Path $Jdk 'bin\jar.exe') cf (Join-Path $root ("mod\" + $jarName)) -C $classesDir .
if ($LASTEXITCODE -ne 0) {
    throw "jar failed with exit code $LASTEXITCODE"
}
Write-Host ("built mod/" + $jarName)
