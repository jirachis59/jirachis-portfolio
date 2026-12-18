
# ==========================================
# Stage 1: Build the Spring Boot application
# ==========================================
FROM eclipse-temurin:25-jdk AS build

WORKDIR /workspace

COPY backend ./backend
COPY database/migrations ./database/migrations

WORKDIR /workspace/backend

RUN chmod +x mvnw && ./mvnw -DskipTests package


# ==========================================
# Stage 2: Run the application
# ==========================================
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build \
    /workspace/backend/target/portfolio-api-0.0.1-SNAPSHOT.jar \
    /app/app.jar

# Give the non-root application user ownership.
RUN chown -R 10001:10001 /app

# Run without root privileges.
USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
