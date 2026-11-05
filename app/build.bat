@echo off
setlocal
if exist out rmdir /s /q out
mkdir out
javac --release 17 -Xlint:all -d out src\main\java\campusconnect_tsa2\*.java
if errorlevel 1 (
    echo Build failed. Check the compiler messages above.
    exit /b 1
)
echo Build successful.
endlocal
