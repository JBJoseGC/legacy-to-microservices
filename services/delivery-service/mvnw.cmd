@REM ---------------------------------------------------------------------------
@REM  Maven Wrapper para CMD y PowerShell
@REM
@REM  Descarga Maven la primera vez y lo cachea en %USERPROFILE%\.m2\wrapper\dists
@REM  No requiere permisos de administrador. Solo necesita Java.
@REM
@REM  Uso:  mvnw.cmd clean test
@REM ---------------------------------------------------------------------------
@echo off
setlocal enabledelayedexpansion

set "MAVEN_VERSION=3.9.9"

set "PROPS=%~dp0.mvn\wrapper\maven-wrapper.properties"
if exist "%PROPS%" (
    for /f "usebackq tokens=1,2 delims==" %%a in ("%PROPS%") do (
        if "%%a"=="mavenVersion" set "MAVEN_VERSION=%%b"
    )
)

set "DIST_DIR=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%"
set "MVN_HOME=%DIST_DIR%\apache-maven-%MAVEN_VERSION%"
set "MVN_CMD=%MVN_HOME%\bin\mvn.cmd"

if not exist "%JAVA_HOME%\bin\java.exe" (
    where java >nul 2>&1
    if errorlevel 1 (
        echo ERROR: no se encontro Java. Instala un JDK 21 o define JAVA_HOME.
        exit /b 1
    )
)

if not exist "%MVN_CMD%" (
    echo Maven %MAVEN_VERSION% no esta en cache. Descargando ^(solo esta vez^)...
    if not exist "%DIST_DIR%" mkdir "%DIST_DIR%"

    set "ZIP=%DIST_DIR%\maven.zip"
    set "URL1=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip"
    set "URL2=https://dlcdn.apache.org/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip"
    set "URL3=https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip"

    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
      "$ErrorActionPreference='Stop';" ^
      "$ok=$false;" ^
      "foreach ($u in @('%URL1%','%URL2%','%URL3%')) {" ^
      "  try { Write-Host ('  -> ' + $u); Invoke-WebRequest -Uri $u -OutFile '%ZIP%' -UseBasicParsing; $ok=$true; break }" ^
      "  catch { Write-Host '     fallo, probando el siguiente...' } };" ^
      "if (-not $ok) { Write-Host 'ERROR: no se pudo descargar Maven.'; exit 1 };" ^
      "Write-Host 'Extrayendo...';" ^
      "Expand-Archive -Path '%ZIP%' -DestinationPath '%DIST_DIR%' -Force;" ^
      "Remove-Item '%ZIP%' -Force"

    if errorlevel 1 (
        echo ERROR: fallo la descarga o la extraccion de Maven.
        echo Si estas detras de un proxy corporativo, configura HTTPS_PROXY
        echo o descarga el zip manualmente en: %DIST_DIR%
        exit /b 1
    )

    if not exist "%MVN_CMD%" (
        echo ERROR: la extraccion no produjo %MVN_CMD%
        exit /b 1
    )
    echo Maven %MAVEN_VERSION% listo en %MVN_HOME%
)

set "MAVEN_HOME=%MVN_HOME%"
set "M2_HOME=%MVN_HOME%"

call "%MVN_CMD%" %*
exit /b %ERRORLEVEL%
