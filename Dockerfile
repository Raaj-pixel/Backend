# Build Stage
FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app

# Copy Maven wrapper and pom.xml first to cache dependencies
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Ensure the Maven wrapper script is executable
RUN chmod +x mvnw

# Go offline (download dependencies) to speed up builds and utilize Docker caching
RUN ./mvnw dependency:go-offline

# Copy the actual source code and build the application
COPY src ./src
RUN ./mvnw package -DskipTests

# Run Stage
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Copy the compiled executable Jar from the build stage
COPY --from=build /app/target/*.jar app.jar

# Render explicitly passes a PORT environment variable to tell the web service what port to listen on.
# We map it securely so Spring Boot binds safely.
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar app.jar"]
