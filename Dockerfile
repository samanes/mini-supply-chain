FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/target/*.jar app.jar
EXPOSE 8080
ENV APP_JWT_SECRET="change-me-please-change-me-please-32bytes-minimum"
ENTRYPOINT ["sh","-c","java -XX:+UseZGC -Dapp.jwt.secret=${APP_JWT_SECRET} -jar /app/app.jar"]