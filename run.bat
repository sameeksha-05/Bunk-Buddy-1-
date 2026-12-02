@echo off
cd /d "%~dp0"
javac -d out src\com\attend\*.java src\com\attend\subject\*.java src\com\attend\tracker\*.java src\com\attend\alert\*.java src\com\attend\exception\*.java src\com\attend\server\*.java src\com\attend\auth\*.java src\com\attend\menu\*.java
if errorlevel 1 (pause & exit /b 1)
start "" cmd /c "timeout /t 3 >nul & start http://localhost:8080"
java -cp out com.attend.Main
pause
