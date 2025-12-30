# Multi-stage build for Database Management Application

# Stage 1: Build with Maven
FROM maven:3.8-openjdk-11 AS builder

WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy source code and build
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime with Tomcat
FROM tomcat:9-jdk11

# Remove default Tomcat applications
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy WAR file from builder stage
COPY --from=builder /app/target/database-management-app.war /usr/local/tomcat/webapps/database-management-app.war

# Create directory for SQLite database
RUN mkdir -p /root

# Expose Tomcat port
EXPOSE 8080

# Set environment variables
ENV CATALINA_OPTS="-Xms512m -Xmx1024m"

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/database-management-app/ || exit 1

# Start Tomcat
CMD ["catalina.sh", "run"]
