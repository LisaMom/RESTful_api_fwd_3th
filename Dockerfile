
# Build stage (Java 25)
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew && ./gradlew clean bootJar -x test --no-daemon

# Extract the executable Spring Boot jar (excludes -plain.jar)
RUN JAR_FILE=$(find . -path "*/build/libs/*.jar" ! -name "*-plain.jar" | head -n 1) && \
    cp "$JAR_FILE" /app/app.jar

# Runtime stage (Java 25)
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/app.jar app.jar
EXPOSE 1212
CMD ["sh", "-c", "java -Dserver.port=${PORT:-1280} -jar app.jar"]