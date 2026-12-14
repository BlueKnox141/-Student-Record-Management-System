@echo off
setlocal
cd /d "%~dp0"
set "JDK_BIN="
if defined JAVA_HOME set "JDK_BIN=%JAVA_HOME%\bin\"
set "DRIVER=lib\sqlite-jdbc-3.51.1.0.jar"
if not exist build\classes mkdir build\classes
"%JDK_BIN%javac" --release 17 -encoding UTF-8 -cp "%DRIVER%" -d build\classes src\studentrecords\*.java || exit /b 1
"%JDK_BIN%jar" --create --file StudentRecords.jar --manifest manifest.mf -C build\classes studentrecords || exit /b 1
if /i not "%~1"=="test" exit /b 0
if not exist build\tests mkdir build\tests
"%JDK_BIN%javac" --release 17 -encoding UTF-8 -cp "StudentRecords.jar;%DRIVER%" -d build\tests tests\studentrecords\*.java || exit /b 1
"%JDK_BIN%java" --enable-native-access=ALL-UNNAMED -cp "build\tests;StudentRecords.jar;%DRIVER%" studentrecords.AssessmentTest
exit /b %errorlevel%
