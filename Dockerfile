# Use an official OpenJDK runtime as a parent image
FROM openjdk:21-slim
# Set the working directory in the container
WORKDIR /app

# Copy the Maven wrapper and the project description file
COPY .mvn/ .mvn
COPY mvnw pom.xml ./

# Download project dependencies
RUN ./mvnw dependency:go-offline

# Copy the project source
COPY src ./src

# Package the application
RUN ./mvnw package -DskipTests

# The port the application will run on
EXPOSE 8080

# Command to run the application
ENTRYPOINT ["java", "-jar", "target/digitalhubpro-0.0.1-SNAPSHOT.jar"]
