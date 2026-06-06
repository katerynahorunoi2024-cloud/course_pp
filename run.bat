@echo off
cd /d "%~dp0"
echo Starting Taxi Park...

if exist mvnw.cmd (
	call mvnw.cmd -q javafx:run
	exit /b %errorlevel%
)

where mvn >nul 2>nul
if %errorlevel%==0 (
	call mvn -q javafx:run
	exit /b %errorlevel%
)

echo Maven was not found (mvn).
echo Install Maven and add it to PATH, or generate wrapper with: mvn -N wrapper
exit /b 1
