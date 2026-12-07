@REM ----------------------------------------------------------------------------
@REM Maven Wrapper (Windows). Descarga la version de Maven fijada en
@REM .mvn\wrapper\maven-wrapper.properties y ejecuta Maven con los mismos argumentos.
@REM Uso: mvnw.cmd clean verify
@REM ----------------------------------------------------------------------------
@echo off
setlocal
set "MVNW_BASE=%~dp0"
set "MVNW_HOME="
for /f "usebackq delims=" %%i in (`powershell -NoProfile -ExecutionPolicy Bypass -File "%MVNW_BASE%.mvn\wrapper\mvnw.ps1"`) do set "MVNW_HOME=%%i"
if not defined MVNW_HOME (
  echo mvnw: no se pudo preparar Maven 1>&2
  exit /b 1
)
set "MAVEN_PROJECTBASEDIR=%MVNW_BASE%"
call "%MVNW_HOME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
