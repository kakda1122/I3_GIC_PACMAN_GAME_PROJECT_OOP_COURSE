@echo off
REM Builds and starts Maze Chase on Windows. Requires JDK 17 or newer.
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
echo Compiling...
javac --release 17 -encoding UTF-8 --source-path src -d out src\mazechase\MazeChaseApp.java
if errorlevel 1 (
    echo.
    echo Build failed. Make sure a JDK 17+ is installed and "javac" is on your PATH.
    pause
    exit /b 1
)

echo Starting Maze Chase...
java -cp out mazechase.MazeChaseApp
