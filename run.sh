#!/usr/bin/env sh
# Builds and starts Maze Chase on macOS / Linux. Requires JDK 17 or newer.
set -e
cd "$(dirname "$0")"

rm -rf out
echo "Compiling..."
javac --release 17 -encoding UTF-8 --source-path src -d out src/mazechase/MazeChaseApp.java

echo "Starting Maze Chase..."
java -cp out mazechase.MazeChaseApp
