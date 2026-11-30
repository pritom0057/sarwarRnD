FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY chat-service/pom.xml chat-service/
RUN mvn dependency:resolve -pl chat-service -am -q
COPY chat-service/src chat-service/src
RUN mvn package -pl chat-service -am -DskipTests -q

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/chat-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
