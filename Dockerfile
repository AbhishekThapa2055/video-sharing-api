
# ========================================
# STAGE 1: BUILD SPRING BOOT APPLICATION
# ========================================

FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration
COPY pom.xml .

# Copy application source code
COPY src ./src

# Build Spring Boot JAR
RUN mvn -B -DskipTests package


# ========================================
# STAGE 2: RUN APPLICATION
# ========================================

FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy generated JAR from build stage
COPY --from=build /app/target/*.jar app.jar

# Application port
EXPOSE 8080

# Start Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
