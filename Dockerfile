FROM gradle:8.4-jdk21 AS builder
WORKDIR /app

# Copy everything Gradle-related
COPY gradlew ./
COPY gradle ./gradle
COPY *.gradle* ./

# Pre-fetch dependencies
RUN ./gradlew dependencies --no-daemon || true

# Copy source code
COPY src ./src

RUN ./gradlew clean build -x test --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]