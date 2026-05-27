# ---- Etapa de construcción ----
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copiar descriptor de dependencias primero (aprovecha caché de capas)
COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .

RUN chmod +x mvnw

# Descargar dependencias (cacheado si pom.xml no cambia)
RUN ./mvnw dependency:go-offline -B

# Copiar código fuente y compilar
COPY src ./src
RUN ./mvnw package -DskipTests -B

# ---- Etapa de ejecución ----
FROM eclipse-temurin:21-jre-alpine AS runtime

LABEL maintainer="Audifarma <tech@audifarma.com.co>"
LABEL application="clientes-microservice"
LABEL version="1.0.0"

# Usuario no-root por seguridad
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copiar el JAR desde la etapa de construcción
COPY --from=builder /app/target/clientes-microservice-*.jar app.jar

# Cambiar propietario al usuario no-root
RUN chown appuser:appgroup app.jar

USER appuser

# Puerto expuesto
EXPOSE 8080

# Variables de entorno configurables
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseContainerSupport"
ENV SPRING_PROFILES_ACTIVE="default"

# Health check de Docker
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
