<#
.SYNOPSIS
Prepares .\runtime for the test network (works without bash): jars, Velocity forwarding secret, per-server Paper settings, .env and all folders.

.DESCRIPTION
Without parameters the Packsmith jars are taken from runtime\plugins (Packsmith-Paper-*.jar and Packsmith-Velocity-*.jar). The jars are not part
of this repository. The optional example plugin jar is read from ..\api-plugin\build\libs. The environment variable MINECRAFT_EULA is written to
.env when .env does not exist yet; read https://aka.ms/MinecraftEULA yourself before you set it to TRUE.

.EXAMPLE
.\prepare.ps1

.EXAMPLE
.\prepare.ps1 -PaperJar C:\build\Packsmith-Paper-0.1.0-SNAPSHOT.jar -VelocityJar C:\build\Packsmith-Velocity-0.1.0-SNAPSHOT.jar
#>
param(
    [string]$PaperJar,
    [string]$VelocityJar
)

$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$utf8 = New-Object System.Text.UTF8Encoding($false)

$folders = @(
    'runtime\plugins', 'runtime\lobby-plugins', 'runtime\velocity\plugins\packsmith',
    'runtime\lobby\data', 'runtime\survival\data', 'runtime\test\data',
    'extra-packs\1', 'extra-packs\2', 'extra-packs\3'
)
foreach ($folder in $folders) {
    New-Item -ItemType Directory -Force -Path $folder | Out-Null
}

function Get-Newest([string[]]$Patterns) {
    $found = foreach ($pattern in $Patterns) { Get-ChildItem -Path $pattern -File -ErrorAction SilentlyContinue }
    $found | Sort-Object LastWriteTime -Descending | Select-Object -First 1
}

if ($PaperJar -and $VelocityJar) {
    $paper = Get-Item -LiteralPath $PaperJar -ErrorAction SilentlyContinue
    $velocity = Get-Item -LiteralPath $VelocityJar -ErrorAction SilentlyContinue
} else {
    $paper = Get-Newest @('runtime\plugins\Packsmith-Paper-*.jar')
    $velocity = Get-Newest @('runtime\plugins\Packsmith-Velocity-*.jar', 'runtime\velocity\plugins\Packsmith-Velocity-*.jar')
}
if (-not $paper -or -not $velocity) {
    Write-Error 'Put Packsmith-Paper-<version>.jar and Packsmith-Velocity-<version>.jar into runtime\plugins (or pass -PaperJar and -VelocityJar), then run this again.'
}

# Keep copies first: the sources may be among the files that are removed. Two Packsmith jars in one plugins folder would be a duplicate plugin name.
$temp = Join-Path ([System.IO.Path]::GetTempPath()) ([System.Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $temp | Out-Null
try {
    $paperCopy = Join-Path $temp 'paper.jar'
    $velocityCopy = Join-Path $temp 'velocity.jar'
    Copy-Item -LiteralPath $paper.FullName -Destination $paperCopy
    Copy-Item -LiteralPath $velocity.FullName -Destination $velocityCopy
    Remove-Item -Path 'runtime\plugins\Packsmith-*.jar', 'runtime\lobby-plugins\Packsmith-*.jar', 'runtime\velocity\plugins\Packsmith-*.jar' -ErrorAction SilentlyContinue
    Copy-Item -LiteralPath $paperCopy -Destination (Join-Path 'runtime\plugins' $paper.Name)
    Copy-Item -LiteralPath $paperCopy -Destination (Join-Path 'runtime\lobby-plugins' $paper.Name)
    Copy-Item -LiteralPath $velocityCopy -Destination (Join-Path 'runtime\velocity\plugins' $velocity.Name)
} finally {
    Remove-Item -LiteralPath $temp -Recurse -Force -ErrorAction SilentlyContinue
}

# The lobby has its own plugins folder: Packsmith plus the API example plugin, which only the lobby loads.
$example = Get-Newest @('..\api-plugin\build\libs\Packsmith-ApiExample-*.jar')
if ($example) {
    Copy-Item -LiteralPath $example.FullName -Destination 'runtime\lobby-plugins\'
} else {
    Write-Warning 'The example plugin ..\api-plugin is not built; the lobby starts without it (see ..\api-plugin\README.md).'
}

$secretFile = 'runtime\forwarding.secret'
if (-not (Test-Path -LiteralPath $secretFile)) {
    $bytes = New-Object byte[] 24
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($bytes)
    $rng.Dispose()
    $generated = ([Convert]::ToBase64String($bytes)) -replace '[/+=]', ''
    [System.IO.File]::WriteAllText((Join-Path $PSScriptRoot $secretFile), $generated, $utf8)
}
$secret = [System.IO.File]::ReadAllText((Join-Path $PSScriptRoot $secretFile)).Trim()
[System.IO.File]::WriteAllText((Join-Path $PSScriptRoot 'runtime\velocity\forwarding.secret'), $secret, $utf8)
Copy-Item -LiteralPath 'config\velocity\relay-config.yml' -Destination 'runtime\velocity\plugins\packsmith\config.yml' -Force

foreach ($server in 'lobby', 'survival', 'test') {
    $yaml = "proxies:`n  velocity:`n    enabled: true`n    online-mode: false`n    secret: `"$secret`"`n"
    [System.IO.File]::WriteAllText((Join-Path $PSScriptRoot "runtime\$server\paper-global.yml"), $yaml, $utf8)
}

if (-not (Test-Path -LiteralPath '.env')) {
    if ($env:MINECRAFT_EULA) {
        [System.IO.File]::WriteAllText((Join-Path $PSScriptRoot '.env'), "MINECRAFT_EULA=$($env:MINECRAFT_EULA)`n", $utf8)
        Write-Host 'Wrote .env from the environment variable MINECRAFT_EULA.'
    } else {
        Copy-Item -LiteralPath '.env.example' -Destination '.env'
        Write-Host 'Created .env. Read https://aka.ms/MinecraftEULA and set MINECRAFT_EULA=TRUE in it yourself.'
    }
}
Write-Host "Prepared. Next: 'docker compose up' (MINECRAFT_EULA must be set in .env)."
