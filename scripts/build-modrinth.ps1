$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$dist = Join-Path $root 'dist-modrinth'

New-Item -ItemType Directory -Force -Path $dist | Out-Null

function Invoke-Build {
    param(
        [string] $ProjectDir,
        [string[]] $Arguments,
        [string] $JarDir,
        [string] $JarName
    )

    Push-Location $ProjectDir
    try {
        & (Join-Path $root 'gradlew.bat') @Arguments
        if ($LASTEXITCODE -ne 0) {
            throw "Gradle build failed in $ProjectDir"
        }
    }
    finally {
        Pop-Location
    }

    $jar = Join-Path $JarDir $JarName
    if (!(Test-Path -LiteralPath $jar)) {
        throw "No jar found: $jar"
    }

    Copy-Item -LiteralPath $jar -Destination (Join-Path $dist $JarName) -Force
    Write-Host "Built $JarName"
}

$legacy = Join-Path $root 'versions/1.21.1'

Invoke-Build $legacy @(
    'clean',
    'build',
    '-Pminecraft_version=1.21.1',
    '-Pyarn_mappings=1.21.1+build.3',
    '-Pfabric_api_version=0.116.13+1.21.1',
    '-Pcompat_source=1.21.1',
    '-PminecraftDependency=>=1.21 <=1.21.8',
    '-ParchiveName=rename-tag-1.21-1.21.8'
) (Join-Path $legacy 'build/libs') 'rename-tag-1.21-1.21.8-1.0.0+1.21.1.jar'

Invoke-Build $legacy @(
    'clean',
    'build',
    '-Pminecraft_version=1.21.11',
    '-Pyarn_mappings=1.21.11+build.6',
    '-Pfabric_api_version=0.141.4+1.21.11',
    '-Pcompat_source=1.21.11',
    '-PminecraftDependency=>=1.21.9 <=1.21.11',
    '-ParchiveName=rename-tag-1.21.9-1.21.11'
) (Join-Path $legacy 'build/libs') 'rename-tag-1.21.9-1.21.11-1.0.0+1.21.11.jar'

Invoke-Build $root @(
    'clean',
    'build',
    '-PtargetVersion=26.1',
    '-PminecraftDependency=>=26.1 <=26.2',
    '-ParchiveName=rename-tag-26.1-26.2'
) (Join-Path $root 'build/libs') 'rename-tag-26.1-26.2-1.0.0+26.1.jar'
