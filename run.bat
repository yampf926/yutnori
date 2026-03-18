@echo off
setlocal

if not exist "%~dp0dist\yutnori.jar" (
  call "%~dp0build.bat"
  if errorlevel 1 exit /b 1
)

java -jar "%~dp0dist\yutnori.jar"
