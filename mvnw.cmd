@echo off
@REM Maven Wrapper - run Maven without installing it
if "%JAVA_HOME%"=="" (
  for /f "tokens=*" %%i in ('where java 2^>nul') do set JAVA_EXE=%%i
  for %%i in ("%JAVA_EXE%") do set JAVA_HOME=%%~dpi..
  set "JAVA_HOME=%JAVA_HOME:%~dp0=%%"
)
set "MAVEN_PROJECTBASEDIR=%~dp0"
set "WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"
set "WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain"

"%JAVA_HOME%\bin\java.exe" -classpath "%WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" %WRAPPER_LAUNCHER% %*
exit /B %ERRORLEVEL%
