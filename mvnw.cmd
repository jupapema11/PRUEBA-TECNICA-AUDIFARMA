@REM Maven Wrapper
@REM ----------------------------------------------------------------------------
@IF "%MAVEN_WRAPPER_JAR%"=="" (
  SET MAVEN_WRAPPER_JAR=%~dp0.mvn\wrapper\maven-wrapper.jar
)
@IF EXIST "%MAVEN_WRAPPER_JAR%" (
  java %MAVEN_WRAPPER_OPTS% -classpath "%MAVEN_WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
) ELSE (
  mvn %*
)