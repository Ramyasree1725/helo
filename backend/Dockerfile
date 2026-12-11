FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/mineops-erp-1.0.0.jar app.jar
EXPOSE 8098
ENTRYPOINT ["java", "-jar", "app.jar"]
