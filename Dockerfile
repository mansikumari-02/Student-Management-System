# ===============================================================
# Multi-stage Dockerfile for Student Management System
# Stage 1: Build with Maven
# Stage 2: Run with JRE (slim)
# ===============================================================

# ---- Stage 1: Build ----
FROM maven:3.9.6-eclipse-temurin-17 AS builder

LABEL stage=builder

WORKDIR /app

# Copy Maven POM and download dependencies first (cache layer)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy full source code
COPY src ./src

# Build the WAR, skip tests (tests run in CI pipeline)
RUN mvn clean package -DskipTests -B

# ---- Stage 2: Run ----
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="Student Management System"
LABEL version="1.0.0"
LABEL description="Spring Boot Student Management System with SQLite"

# Create non-root user for security
RUN addgroup -S smsgroup && adduser -S smsuser -G smsgroup

WORKDIR /app

# Create directories for SQLite DB and logs
RUN mkdir -p /app/data /app/logs && \
    chown -R smsuser:smsgroup /app

# Copy built WAR from builder stage
COPY --from=builder /app/target/student-management-system.war ./app.war

# Switch to non-root user
USER smsuser

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# JVM options for production
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -XX:+HeapDumpOnOutOfMemoryError"

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.war"]
