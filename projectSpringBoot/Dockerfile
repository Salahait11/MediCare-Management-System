# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests package

# ---- Runtime stage ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN apk add --no-cache wget \
    && addgroup -S spring && adduser -S spring -G spring \
    && mkdir -p /app/images \
    && chown -R spring:spring /app

COPY --from=build /app/target/*.jar /app/app.jar

USER spring

ENV SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/hms?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC \
    SPRING_DATASOURCE_USERNAME=hms \
    SPRING_DATASOURCE_PASSWORD=hms \
    IMAGES_DIR=/app/images \
    SERVER_PORT=8080

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
