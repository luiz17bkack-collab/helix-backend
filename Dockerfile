FROM maven:3.9.9-eclipse-temurin-22 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:22.0.2_9-jre-jammy

WORKDIR /app

COPY --from=build /app/target/GerenciamentoDeOficina-1.0-SNAPSHOT.jar app.jar

EXPOSE 10000

ENTRYPOINT ["java", "-Xms64m", "-Xmx256m", "-jar", "app.jar"]