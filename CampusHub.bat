@echo off
cd /d "%~dp0"
java -jar CampusHub.jar
if errorlevel 1 pause
