# Use lightweight Java 21 base image
FROM eclipse-temurin:21-jdk-alpine

# Create a non-root user (if not already in the base image)
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Set working directory
WORKDIR /app

# Copy the JAR file from your build output into the image
COPY applications/app-service/build/libs/*.jar app.jar

# Optional JVM options (tuned for containers)
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=70 -Djava.security.egd=file:/dev/./urandom"

# Use non-root user
USER appuser

# Expose application port (optional, depends on your app)
EXPOSE 8080

# Run the JAR
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
