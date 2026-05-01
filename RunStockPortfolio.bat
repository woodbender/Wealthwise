@echo off
cd /d "%~dp0"

REM Kill any existing Java processes so the H2 file is not locked
taskkill /f /im java.exe >nul 2>&1

REM Clean any existing database lock files
if exist "data\stockportfolio.lock.db" del "data\stockportfolio.lock.db"

REM Fast path: run the compiled app directly with the bundled libraries
if exist "target\classes\App.class" (
	java -cp "target\classes;lib\*;libs\*" App
) else (
	REM Fallback: build and run through Maven if classes are not compiled yet
	call "%~dp0apache-maven-3.9.11\bin\mvn.cmd" -f "%~dp0pom.xml" exec:java
)
