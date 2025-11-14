@echo off
call mvnw.cmd clean package
if %errorlevel% neq 0 (
    pause
    exit /b 1
)

echo.
call mvnw.cmd javafx:run

pause

