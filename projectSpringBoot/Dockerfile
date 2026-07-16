# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
# Use repository root as build context so tests can read repo-level files
WORKDIR /app

# Cache Maven dependencies using BuildKit cache mounts
COPY projectSpringBoot/pom.xml /app/projectSpringBoot/
WORKDIR /app/projectSpringBoot
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q dependency:go-offline

# Only copy exactly what is needed for tests to pass instead of the entire repository
WORKDIR /app
COPY projectSpringBoot projectSpringBoot
COPY docker docker
COPY docker-compose.yml .
COPY angularProject/nginx.conf angularProject/nginx.conf

WORKDIR /app/projectSpringBoot

# Default: run unit tests then package (CI-aligned).
# Local speed only: docker compose build --build-arg SKIP_TESTS=true
ARG SKIP_TESTS=false
# Reduce Docker memory usage
ENV MAVEN_OPTS="-Xmx1g"
RUN --mount=type=cache,target=/root/.m2 \
    if [ "$SKIP_TESTS" = "true" ]; then \
      echo "WARNING: SKIP_TESTS=true — unit tests not run in image build"; \
      mvn -B -q -DskipTests package; \
    else \
      mvn -B -q test package; \
    fi
# ---- Runtime stage ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN apk add --no-cache wget \
    && addgroup -S spring && adduser -S spring -G spring \
    && mkdir -p /app/images \
    && chown -R spring:spring /app

COPY --from=build /app/projectSpringBoot/target/*.jar /app/app.jar

USER spring

ENV SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/hms?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC \
    SPRING_DATASOURCE_USERNAME=hms \
    SPRING_DATASOURCE_PASSWORD=hms \
    IMAGES_DIR=/app/images \
    SERVER_PORT=8080

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
