@echo off
echo ============================================
echo   Texas Hold'em Poker - Build ^& Run
echo ============================================

echo Building project...
call mvn clean compile -q

if %errorlevel% neq 0 (
    echo BUILD FAILED. Check errors above.
    pause
    exit /b 1
)

echo Build successful!
echo Starting game...
call mvn javafx:run

pause
