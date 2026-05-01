param(
    [string]$FrontendDistPath = "frontend\dist\frontend\browser",
    [string]$StaticPath = "src\main\resources\static"
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $FrontendDistPath)) {
    throw "Не найдена папка сборки: $FrontendDistPath. Сначала запусти npm run build в frontend."
}

if (-not (Test-Path $StaticPath)) {
    New-Item -ItemType Directory -Path $StaticPath | Out-Null
}

Get-ChildItem -Path $StaticPath -Force | ForEach-Object {
    Remove-Item -LiteralPath $_.FullName -Recurse -Force
}

Copy-Item -Path (Join-Path $FrontendDistPath '*') -Destination $StaticPath -Recurse -Force

Write-Host "Файлы фронтенда опубликованы в $StaticPath"
