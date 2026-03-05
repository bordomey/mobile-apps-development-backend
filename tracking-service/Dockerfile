# Multi-stage build: copy pre-built JAR from host
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copy the pre-built JAR from the host's build/libs directory
COPY build/libs/tracking-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]