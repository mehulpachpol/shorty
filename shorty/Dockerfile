# --- Stage 1: Build the application ---
FROM maven:3.8.5-openjdk-17 AS build

# Set the working directory inside the container
WORKDIR /app

# Copy the pom.xml file first to leverage Docker's layer caching
COPY pom.xml .

# Download all the project dependencies
RUN mvn dependency:go-offline

# Copy the rest of the source code
COPY src ./src

# Package the application, skipping the tests since we are just building
RUN mvn package -DskipTests


# --- Stage 2: Create the final, lightweight image ---
FROM openjdk:17-jdk-slim

# Set the working directory inside the final container
WORKDIR /app

# Copy ONLY the packaged .jar file from the 'build' stage
COPY --from=build /app/target/*.jar app.jar

# Expose port 8080
EXPOSE 8080

# Run the Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
