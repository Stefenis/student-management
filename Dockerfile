# Stage 1: Build the application
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

# Stage 2: Application runtime
FROM eclipse-temurin:17-jre

WORKDIR /app

# Patch vulnerable operating system packages
RUN apt-get update \
    && apt-get install -y --no-install-recommends --only-upgrade \
       libc-bin libc-gconv-modules-extra libc6 locales \
    && rm -rf /var/lib/apt/lists/*

# Create an unprivileged application user
RUN groupadd --gid 10001 appuser \
    && useradd --uid 10001 --gid 10001 \
       --create-home --no-log-init \
       --shell /usr/sbin/nologin appuser

COPY --from=build /app/target/*.jar app.jar

# Run application as non-root
USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]