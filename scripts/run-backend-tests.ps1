param(
    [string]$MirrorPath = "C:\Temp\TestProjectAscii"
)

$ErrorActionPreference = "Stop"

function Resolve-MavenCommand {
    $candidates = @()

    if (Get-Command mvn -ErrorAction SilentlyContinue) {
        return "mvn"
    }

    $candidates += "C:\Users\Igor\.m2\wrapper\dists\apache-maven-3.9.12-bin\5nmfsn99br87k5d4ajlekdq10k\apache-maven-3.9.12\bin\mvn.cmd"
    $candidates += "C:\Users\Igor\.m2\wrapper\dists\apache-maven-3.9.12\59fe215c0ad6947fea90184bf7add084544567b927287592651fda3782e0e798\bin\mvn.cmd"
    $candidates += "C:\Program Files\JetBrains\IntelliJ IDEA 2024.1.7\plugins\maven\lib\maven3\bin\mvn.cmd"

    foreach ($candidate in $candidates) {
        if (Test-Path $candidate) {
            return $candidate
        }
    }

    throw "Не найден Maven. Добавь mvn в PATH или установи Maven."
}

$repoRoot = Split-Path -Parent $PSScriptRoot
$mavenCommand = Resolve-MavenCommand

New-Item -ItemType Directory -Force -Path $MirrorPath | Out-Null

robocopy $repoRoot $MirrorPath /MIR /XD .git .gradle .gradle-user-home build target frontend\node_modules | Out-Null

Push-Location $MirrorPath
try {
    & $mavenCommand "-Dmaven.repo.local=$MirrorPath\.m2\repository" clean test
    exit $LASTEXITCODE
}
finally {
    Pop-Location
}
