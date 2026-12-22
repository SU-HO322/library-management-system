@echo off
cd /d "%~dp0"

call "%USERPROFILE%\apache-maven-3.10.3\bin\mvn.cmd" -q compile exec:java

if errorlevel 1 pause