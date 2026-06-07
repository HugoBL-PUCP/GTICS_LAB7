FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

COPY target/LAB7-1.0-SNAPSHOT.jar app.jar
COPY src/main/resources/application.conf /app/application.conf

ENTRYPOINT ["java", "-cp", "app.jar"]