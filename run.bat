@echo off
cd /d "%~dp0"
call "%USERPROFILE%\tools\apache-maven-3.9.9\bin\mvn.cmd" -q compile exec:java
if errorlevel 1 pause
