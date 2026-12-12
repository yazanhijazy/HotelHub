@echo off
cd /d "%~dp0"

if not exist out mkdir out

powershell -NoProfile -Command "$sources = @(Get-ChildItem -Path 'src/main/java' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }); javac --release 17 -d out $sources; exit $LASTEXITCODE"

if errorlevel 1 exit /b 1

java -cp out hotelhub.Main %*