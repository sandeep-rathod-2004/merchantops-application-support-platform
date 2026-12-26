@echo off
where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (mvn %*) else (
 echo Maven is not installed. Install Maven 3.9+ or use an IDE with Maven support.
 exit /b 1
)
