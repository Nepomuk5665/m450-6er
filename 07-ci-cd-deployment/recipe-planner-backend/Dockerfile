# Build: Maven baut das jar (ohne Tests, die laufen in der Pipeline)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# Run: nur die Java Runtime und das jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/recipe-planner-backend-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
