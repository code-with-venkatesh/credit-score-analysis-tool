# One Dockerfile for all 5 services. docker-compose.yml passes the name of the service.
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY . .
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:25-jre
ARG SERVICE
WORKDIR /app
COPY --from=build /app/${SERVICE}/target/*.jar app.jar
USER 1000
ENTRYPOINT ["java", "-jar", "app.jar"]
