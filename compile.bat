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
    if exist "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" (
        set "MVN_CMD=C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
    ) else (
        echo [ERROR] Maven was not found on PATH or in IntelliJ IDEA plugins.
        exit /b 1
    )
)

echo Compiling Java 21 project and syncing runtime dependencies...
call "%MVN_CMD%" compile dependency:copy-dependencies -DoutputDirectory=target\lib -DincludeScope=runtime -q
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Compilation failed.
    exit /b %ERRORLEVEL%
)

echo [SUCCESS] Compilation finished. Classes in target\classes, libs in target\lib.
endlocal
