@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -cp "lib/*" -d out shared/*.java admin/*.java customer/*.java test/*.java || (pause & exit /b 1)
java -cp "out;lib/*" TestRunner
pause
