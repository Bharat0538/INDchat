FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Install curl for health checks
RUN apk add --no-cache curl

# Copy all the needed files to build the project
COPY pom.xml ./
COPY shared/ ./shared/
COPY group-service/ ./group-service/

# Install parent POM (in place without moving it)
WORKDIR /app
RUN cd group-service && chmod +x mvnw && ./mvnw -N -f ../pom.xml install

# Install shared module
RUN cd group-service && ./mvnw -f ../shared/pom.xml clean install -DskipTests

# Build the service
WORKDIR /app/group-service
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/group-service/target/*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
