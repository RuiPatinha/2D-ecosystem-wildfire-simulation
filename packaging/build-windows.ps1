# Builds a Windows version that runs without installing Java.
# Usage, from the project folder: .\packaging\build-windows.ps1 0.7.0
param([Parameter(Mandatory)][string]$Version)
$ErrorActionPreference = 'Stop'

$name = 'EcosystemWildfireSimulator'
$out = 'target\windows'

.\mvnw.cmd -q package
if ($LASTEXITCODE -ne 0) { throw 'The build or a test failed.' }

if (Test-Path $out) { Remove-Item $out -Recurse -Force }
New-Item -ItemType Directory "$out\app" | Out-Null
Copy-Item 'target\2D_Ecosystem_wildfire_simulation-1.0-SNAPSHOT.jar' "$out\app\game.jar"

$fxVersion = ([xml](Get-Content pom.xml)).project.properties.'javafx.version'
$javafx = 'base', 'graphics', 'controls' | ForEach-Object {
    "$HOME\.m2\repository\org\openjfx\javafx-$_\$fxVersion\javafx-$_-$fxVersion-win.jar"
}

& "$env:JAVA_HOME\bin\jpackage.exe" --type app-image --name $name --app-version $Version `
    --vendor 'Rui Patinha' --description 'Ecosystem and wildfire simulator' --icon packaging\icon.ico `
    --input "$out\app" --main-jar game.jar --main-class DuckCompany.Main `
    --module-path ($javafx -join ';') --add-modules javafx.controls `
    --java-options '--enable-native-access=javafx.graphics' `
    --jlink-options '--strip-debug --no-header-files --no-man-pages --compress zip-6' --dest $out
if ($LASTEXITCODE -ne 0) { throw 'jpackage failed.' }

Compress-Archive "$out\$name" "$out\$name-windows.zip"
Get-Item "$out\$name-windows.zip"
