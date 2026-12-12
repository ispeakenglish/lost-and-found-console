@echo off
setlocal
cd /d "%~dp0"

if not defined MYSQL_USER set "MYSQL_USER=root"
if not defined MYSQL_PASSWORD set "MYSQL_PASSWORD="

if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" goto java_ready
set "JAVA_HOME="
for /f "delims=" %%J in ('where java 2^>nul') do if not defined JAVA_HOME for %%D in ("%%~dpJ..") do set "JAVA_HOME=%%~fD"
if not defined JAVA_HOME (
    echo Java 17 or newer was not found. Install Java, reopen this terminal, and try again.
    pause
    exit /b 1
)

:java_ready
call "%~dp0mvnw.cmd" "-Dmaven.repo.local=%TEMP%\lostfound-m2" compile exec:java
exit /b %errorlevel%
