@echo off
cd /d "%~dp0"
javac HuffmanCodec.java HuffmanApp.java
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)
java HuffmanApp
