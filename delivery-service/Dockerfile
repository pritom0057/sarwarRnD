FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY delivery-service/pom.xml delivery-service/
RUN mvn dependency:resolve -pl delivery-service -am -q
COPY delivery-service/src delivery-service/src
RUN mvn package -pl delivery-service -am -DskipTests -q

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/delivery-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
