@echo off
echo ============================================
echo  Compiling Smart Habit ^& Task Organizer...
echo ============================================
javac -cp ".;lib/*" model\*.java service\*.java database\*.java ui\*.java Main.java
if %ERRORLEVEL% EQU 0 (
    echo [SUCCESS] Compilation complete!
) else (
    echo [ERROR] Compilation failed. Check errors above.
)
pause
