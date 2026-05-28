@echo off
REM JAgent4J Build Script
REM Set JAVA_HOME to Java 21 and run Gradle

REM Find Java 21
for /f "tokens=*" %%i in ('where java 2^>nul') do (
    for /f "delims=" %%j in ("%%~dpi") do (
        if /i "%%j" neq "%JAVA_HOME%\bin\" (
            echo Checking: %%j
            if exist "%%j\..\..\java.exe" (
                for /f "tokens=*" %%k in ('"%%j\..\..\java.exe" -version 2^>^&1 ^| findstr /i "version"') do (
                    echo %%k
                )
            )
        )
    )
)

REM Try to find JDK 21 location
set JDK21_PATH=
for /r "C:\Program Files" %%p in (java.exe) do (
    for /f "tokens=*" %%v in ('"%%p" -version 2^>^&1 ^| findstr /i "21"') do (
        if not defined JDK21_PATH (
            for %%d in ("%%~dp") do set JDK21_PATH=%%~dp..\
        )
    )
)

REM If JDK21_PATH found, use it
if defined JDK21_PATH (
    echo Using Java 21 from: %JDK21_PATH%
    set JAVA_HOME=%JDK21_PATH%
    set PATH=%JAVA_HOME%bin;%PATH%
) else (
    echo Warning: Could not find Java 21, using current JAVA_HOME: %JAVA_HOME%
)

REM Run Gradle
echo Building JAgent4J...
cd /d "%~dp0"
call gradlew.bat %*

pause
