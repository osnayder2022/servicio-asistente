# El contexto de construcción debe ser la raíz del repositorio.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY .mvn .mvn
COPY mvnw ./
RUN ./mvnw -B dependency:go-offline

COPY src src
RUN ./mvnw -B package -DskipTests

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

RUN groupadd --system asistente && useradd --system --gid asistente asistente
COPY --from=build /workspace/target/*.jar app.jar

USER asistente:asistente
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
