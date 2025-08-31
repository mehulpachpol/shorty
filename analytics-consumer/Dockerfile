# Stage 1: Build the application using Maven
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Build the project and create the executable JAR
RUN mvn clean package -DskipTests

# Stage 2: Create the final, lightweight production image
FROM openjdk:17-jdk-slim
WORKDIR /app
# Copy the built JAR file from the 'build' stage
COPY --from=build /app/target/analytics-consumer-0.0.1-SNAPSHOT.jar app.jar
# The command to run when the container starts
CMD ["java", "-jar", "app.jar"]