#!/bin/sh
# Maven Wrapper script
# ----------------------------------------------------------------------------
MAVEN_PROJECTBASEDIR="${MAVEN_BASEDIR:-$(pwd)}"
MAVEN_WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"
MAVEN_WRAPPER_PROPERTIES="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.properties"

if [ -f "$MAVEN_WRAPPER_JAR" ]; then
    exec java $MAVEN_WRAPPER_OPTS -classpath "$MAVEN_WRAPPER_JAR" \
        org.apache.maven.wrapper.MavenWrapperMain "$@"
else
    exec mvn "$@"
fi