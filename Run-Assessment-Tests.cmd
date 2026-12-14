@echo off
setlocal
cd /d "%~dp0"
if not exist "StudentRecords.jar" (
    echo Extract the assessment files next to StudentRecords.jar.
    pause
    exit /b 1
)
set "JAVA_CMD="
for /d %%R in (".runtime\*") do if not defined JAVA_CMD if exist "%%~R\bin\java.exe" set "JAVA_CMD=%%~R\bin\java.exe"
if not defined JAVA_CMD if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
if not defined JAVA_CMD set "JAVA_CMD=java.exe"
"%JAVA_CMD%" --enable-native-access=ALL-UNNAMED -jar AssessmentResults.jar
set "TEST_EXIT=%errorlevel%"
if not "%TEST_EXIT%"=="0" pause
exit /b %TEST_EXIT%
