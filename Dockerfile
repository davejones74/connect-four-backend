# Use an Eclipse Temurin OpenJDK runtime as a parent image
FROM eclipse-temurin:26-jre-ubi10-minimal

# Set the working directory in the container to /app
WORKDIR /app

# Copy the compiled JAR file from your build process into the container at /app
COPY build/libs/Connect4Backend-1.0-SNAPSHOT.jar app.jar

# Make port 8080 available to the world outside this container
EXPOSE 8080

# Define environment variable
ENV JAVA_OPTS=""

# Run the application using CMD which defines your runtime
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
