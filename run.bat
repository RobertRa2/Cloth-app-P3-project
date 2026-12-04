@echo off
setlocal

where java >nul 2>&1
if %ERRORLEVEL% equ 0 (
    set "JAVA_CMD=java"
) else (
    if exist "C:\Users\rober\.jdks\temurin-24.0.2\bin\java.exe" (
        set "JAVA_CMD=C:\Users\rober\.jdks\temurin-24.0.2\bin\java.exe"
    ) else (
        echo [ERROR] java not found. Set JAVA_HOME.
        exit /b 1
    )
)

if not exist target\classes call compile.bat
if not exist target\lib call compile.bat

"%JAVA_CMD%" -cp "target\classes;target\lib\*" wardrobe.Main %*
endlocal
