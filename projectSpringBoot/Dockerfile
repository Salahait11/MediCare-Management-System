# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
# Use repository root as build context so tests can read repo-level files
WORKDIR /app

# Copy the entire repository into the image so tests that assert the
# presence of files at the project root (docker-compose.yml, docker/, angularProject/nginx.conf, etc.)
# can succeed during the Maven test phase.
COPY . /app

# Run Maven from the projectSpringBoot module
WORKDIR /app/projectSpringBoot
RUN mvn -B -q -f pom.xml dependency:go-offline

# Default: run unit tests then package (CI-aligned).
# Local speed only: docker compose build --build-arg SKIP_TESTS=true
ARG SKIP_TESTS=false
RUN if [ "$SKIP_TESTS" = "true" ]; then \
      echo "WARNING: SKIP_TESTS=true — unit tests not run in image build"; \
      mvn -B -q -f pom.xml -DskipTests package; \
    else \
      mvn -B -q -f pom.xml test package; \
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
