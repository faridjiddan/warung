# Build application with Maven & Java 21
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build

# Download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B || true

# Copy source code and build JAR file
COPY src ./src
RUN mvn clean package -DskipTests -B

# Light runtime based on JRE 21
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Run container 
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

COPY --from=builder /build/target/*.jar app.jar

# Set memori JVM (configurable in docker-compose.yml)
ENV JAVA_OPTS="-Xms128m -Xmx256m -XX:+UseSerialGC"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]