# Builds TwiceCursed.jar with nothing but a JDK (21 or newer).
# Usage: .\build.ps1 [-Out output-dir]   (default: build)
param([string]$Out = 'build')
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

if (Test-Path -LiteralPath "$Out\classes") { Remove-Item -Recurse -Force -LiteralPath "$Out\classes" }
New-Item -ItemType Directory -Force "$Out\classes" | Out-Null
# Relative names keep accents in the path of this folder out of the list, which javac would misread.
Get-ChildItem -Recurse src\main\java -Filter *.java |
    ForEach-Object { '"' + ((Resolve-Path -Relative -LiteralPath $_.FullName) -replace '\\', '/') + '"' } |
    Set-Content -Encoding ascii -LiteralPath "$Out\sources.txt"
javac --release 21 -encoding UTF-8 -d "$Out\classes" "@$Out\sources.txt"
if ($LASTEXITCODE -ne 0) { throw "javac failed" }
Copy-Item -Recurse src\main\resources\* "$Out\classes\"
if (-not (Get-Command jar -ErrorAction SilentlyContinue)) {
    Write-Host "Compiled to $Out\classes ('jar' tool not on PATH, skipping the jar)."
    Write-Host "Play: java -cp $Out\classes io.github.lucasstml.towerrogue.Main"
    exit 0
}
jar --create --file "$Out\TwiceCursed.jar" --main-class io.github.lucasstml.towerrogue.Main -C "$Out\classes" .
if ($LASTEXITCODE -ne 0) { throw "jar failed" }

Write-Host "Built $Out\TwiceCursed.jar"
Write-Host "Play:                java -jar $Out\TwiceCursed.jar"
Write-Host "Determinism check:   java -jar $Out\TwiceCursed.jar --verify-determinism"
Write-Host "Balance report:      java -jar $Out\TwiceCursed.jar --balance-report 20"
