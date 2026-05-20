@echo off
echo ============================================
echo   JavaFX Multi-Client Chat App
echo ============================================
echo Building...
call mvn clean compile -q
if %errorlevel% neq 0 (
    echo BUILD FAILED.
    pause
    exit /b 1
)
echo Build successful! Starting...
call mvn javafx:run
pause
