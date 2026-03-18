@echo off
setlocal

set ROOT=%~dp0
set DIST=%ROOT%dist
set CLASSES=%DIST%\classes

if exist "%CLASSES%" rmdir /s /q "%CLASSES%"
mkdir "%CLASSES%"

javac -d "%CLASSES%" "%ROOT%src\Main.java"
if errorlevel 1 exit /b 1

if exist "%DIST%\yutnori.jar" del /f /q "%DIST%\yutnori.jar"
jar --create --file "%DIST%\yutnori.jar" --main-class Main -C "%CLASSES%" . -C "%ROOT%images" .
if errorlevel 1 exit /b 1

echo Built: %DIST%\yutnori.jar
