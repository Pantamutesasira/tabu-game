# Multi-stage build for the Tabu-KI REST backend.
FROM maven:3.9-eclipse-temurin-23 AS build
WORKDIR /build
COPY pom.xml .
# Warm the local repo cache so dependency downloads are cached across source-only rebuilds.
RUN mvn -q -B dependency:go-offline || true
COPY src ./src
# Docker-specific resources (point db.url/ai.ollama.base-url at the compose service names
# instead of localhost) are baked into the jar at build time by overwriting the default
# classpath resources here, BEFORE packaging. This avoids any runtime classpath/volume-mount
# complexity, since getResourceAsStream only sees what's inside the jar.
COPY docker/db.properties ./src/main/resources/db.properties
COPY docker/ai.properties ./src/main/resources/ai.properties
RUN mvn -q -DskipTests package

FROM eclipse-temurin:23-jre AS runtime
WORKDIR /app
COPY --from=build /build/target/tabu-projekt-backend-1.0-SNAPSHOT.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
