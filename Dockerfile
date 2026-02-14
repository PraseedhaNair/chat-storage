# Use a specific base image that includes Java
FROM eclipse-temurin:21-jdk

# Set the working directory in the container
WORKDIR /app

# Copy the compiled JAR file from the target directory (replace with your actual JAR name)
COPY target/chat-storage-0.0.1-SNAPSHOT.jar app.jar

# Expose the application's port (8080)
EXPOSE 8080

# Command to run the app
ENTRYPOINT ["java", "-jar", "/app.jar"]
