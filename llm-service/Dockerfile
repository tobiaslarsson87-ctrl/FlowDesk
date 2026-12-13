# --- Build stage: compile and package with the Maven wrapper ---
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# Copy build files first so dependencies are cached between builds
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src ./src
RUN ./mvnw package -DskipTests -B

# --- Runtime stage: only the JRE and the finished jar ---
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
