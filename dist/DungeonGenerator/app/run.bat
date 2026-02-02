@echo off
set JAVA_HOME=C:\Program Files\Java\jdk-25.0.2

echo Compiling...
if not exist bin mkdir bin
"%JAVA_HOME%\bin\javac.exe" -d bin src/*.java
if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b
)

echo Running...
"%JAVA_HOME%\bin\java.exe" -cp bin MainFrame
pause
