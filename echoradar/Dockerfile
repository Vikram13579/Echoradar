# Use an official Java runtime as a base image
FROM maven:3.9.6-eclipse-temurin-17 AS builder

# Set the working directory inside the container
WORKDIR /app

# Copy the built jar file from your target folder into the container
# (We will build this jar in the next step)
COPY target/*.jar app.jar

# Expose the port your Spring app runs on (default is 8080)
EXPOSE 8080

# Command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]