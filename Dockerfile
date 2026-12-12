
# Stage 1: Build the Spring Boot application
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Stage 2: Run the Spring Boot application
FROM eclipse-temurin:17-jre

WORKDIR /app

# Apply operating system security updates
RUN apt-get update && \
    apt-get upgrade -y && \
    rm -rf /var/lib/apt/lists/*

# Create a non-root application user
RUN groupadd --gid 10001 appgroup && \
    useradd --uid 10001 --gid 10001 \
    --no-create-home --shell /usr/sbin/nologin appuser

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# Run as an unprivileged user
USER appuser

ENTRYPOINT ["java", "-jar", "app.jar"]
