$ErrorActionPreference = "Stop"

$workDir = "$PWD\colossal-blade-src"
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

if (-not (Test-Path "$workDir\gradlew.bat")) {
    Write-Host "Скачиваю шаблон Fabric Example Mod 1.20.1..."
    New-Item -ItemType Directory -Force -Path $workDir | Out-Null
    Invoke-WebRequest -Uri "https://github.com/FabricMC/fabric-example-mod/archive/refs/heads/1.20.1.zip" -OutFile "$workDir\fabric-template.zip"
    Expand-Archive -Path "$workDir\fabric-template.zip" -DestinationPath "$workDir\tmp" -Force
    Get-ChildItem "$workDir\tmp\fabric-example-mod-1.20.1" | Move-Item -Destination $workDir -Force
    Remove-Item "$workDir\tmp", "$workDir\fabric-template.zip" -Recurse -Force
}

Write-Host "Копирую исходники мода..."
Copy-Item -Path "$scriptDir\src\*" -Destination "$workDir\src" -Recurse -Force

Set-Location $workDir
Write-Host "Запускаю сборку Gradle..."
.\gradlew.bat build
Write-Host "Готово! Ищите .jar в $workDir\build\libs\"
