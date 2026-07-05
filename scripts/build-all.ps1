$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$dist = Join-Path $root 'dist'

New-Item -ItemType Directory -Force -Path $dist | Out-Null

function Invoke-Build {
    param(
        [string] $ProjectDir,
        [string[]] $Arguments,
        [string] $JarDir,
        [string] $JarPattern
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

    $jar = Get-ChildItem -Path $JarDir -Filter $JarPattern |
        Where-Object { $_.Name -notlike '*sources*' -and $_.Name -notlike '*dev*' } |
        Select-Object -First 1

    if ($null -eq $jar) {
        throw "No jar found matching $JarPattern"
    }

    Copy-Item -LiteralPath $jar.FullName -Destination (Join-Path $dist $jar.Name) -Force
    Write-Host "Built $($jar.Name)"
}

$legacy = Join-Path $root 'versions/1.21.1'
$legacyTargets = @(
    @{ mc = '1.21';    yarn = '1.21+build.9';    fabric = '0.102.0+1.21';    compat = '1.21.1'  },
    @{ mc = '1.21.1';  yarn = '1.21.1+build.3';  fabric = '0.116.13+1.21.1'; compat = '1.21.1'  },
    @{ mc = '1.21.2';  yarn = '1.21.2+build.1';  fabric = '0.106.1+1.21.2';  compat = '1.21.1'  },
    @{ mc = '1.21.3';  yarn = '1.21.3+build.2';  fabric = '0.114.1+1.21.3';  compat = '1.21.1'  },
    @{ mc = '1.21.4';  yarn = '1.21.4+build.8';  fabric = '0.119.4+1.21.4';  compat = '1.21.1'  },
    @{ mc = '1.21.5';  yarn = '1.21.5+build.1';  fabric = '0.128.2+1.21.5';  compat = '1.21.1'  },
    @{ mc = '1.21.6';  yarn = '1.21.6+build.1';  fabric = '0.128.2+1.21.6';  compat = '1.21.1'  },
    @{ mc = '1.21.7';  yarn = '1.21.7+build.8';  fabric = '0.129.0+1.21.7';  compat = '1.21.1'  },
    @{ mc = '1.21.8';  yarn = '1.21.8+build.1';  fabric = '0.136.1+1.21.8';  compat = '1.21.1'  },
    @{ mc = '1.21.9';  yarn = '1.21.9+build.1';  fabric = '0.134.1+1.21.9';  compat = '1.21.11' },
    @{ mc = '1.21.10'; yarn = '1.21.10+build.3'; fabric = '0.138.4+1.21.10'; compat = '1.21.11' },
    @{ mc = '1.21.11'; yarn = '1.21.11+build.6'; fabric = '0.141.4+1.21.11'; compat = '1.21.11' }
)

foreach ($target in $legacyTargets) {
    Invoke-Build $legacy @(
        'clean',
        'build',
        "-Pminecraft_version=$($target.mc)",
        "-Pyarn_mappings=$($target.yarn)",
        "-Pfabric_api_version=$($target.fabric)",
        "-Pcompat_source=$($target.compat)"
    ) (Join-Path $legacy 'build/libs') "rename-tag-$($target.mc)-*.jar"
}

$modernTargets = @('26.1', '26.1.1', '26.1.2', '26.2')
foreach ($version in $modernTargets) {
    Invoke-Build $root @('clean', 'build', "-PtargetVersion=$version") (Join-Path $root 'build/libs') "rename-tag-$version-*.jar"
}
