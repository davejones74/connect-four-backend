# Build stage: compile the Spring Boot application
FROM eclipse-temurin:26-jdk-ubi10-minimal AS build

WORKDIR /app

# Copy Gradle wrapper and build files first to leverage caching
COPY gradlew gradlew.bat settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew

# Download dependencies before copying source (better layer caching)
RUN ./gradlew dependencies --no-daemon || true

# Copy source and build the boot JAR
COPY src ./src
RUN ./gradlew bootJar --no-daemon

# Runtime stage
FROM eclipse-temurin:26-jre-ubi10-minimal

WORKDIR /app

# Copy the compiled JAR from the build stage
COPY --from=build /app/build/libs/Connect4Backend-1.0-SNAPSHOT.jar app.jar

# Make port 8080 available to the world outside this container
EXPOSE 8080

# Define environment variable
ENV JAVA_OPTS=""

# Run the application using CMD which defines your runtime
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
