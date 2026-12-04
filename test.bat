@echo off
setlocal

if not defined JAVA_HOME (
    if exist "C:\Users\rober\.jdks\temurin-24.0.2" (
        set "JAVA_HOME=C:\Users\rober\.jdks\temurin-24.0.2"
    )
)

where mvn >nul 2>&1
if %ERRORLEVEL% equ 0 (
    set "MVN_CMD=mvn"
) else (
    set "MVN_CMD=C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
)

echo Running JUnit 5 test suite...
call "%MVN_CMD%" test
endlocal
