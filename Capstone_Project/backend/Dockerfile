FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY common-lib/pom.xml common-lib/
COPY api-gateway/pom.xml api-gateway/
COPY auth-service/pom.xml auth-service/
COPY event-service/pom.xml event-service/
COPY organizer-service/pom.xml organizer-service/
COPY ticket-service/pom.xml ticket-service/
COPY payment-service/pom.xml payment-service/
COPY checkin-service/pom.xml checkin-service/
COPY notification-service/pom.xml notification-service/
COPY . .
ARG SERVICE_NAME
RUN mvn -pl common-lib,${SERVICE_NAME} -am -DskipTests clean package

FROM eclipse-temurin:21-jre
WORKDIR /app
ARG SERVICE_NAME
COPY --from=build /app/${SERVICE_NAME}/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
