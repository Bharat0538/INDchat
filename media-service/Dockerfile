FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Copy all the needed files to build the project
COPY pom.xml ./
COPY shared/ ./shared/
COPY media-service/ ./media-service/

# Install parent POM (in place without moving it)
WORKDIR /app
RUN cd media-service && chmod +x mvnw && ./mvnw -N -f ../pom.xml install

# Install shared module
RUN cd media-service && ./mvnw -f ../shared/pom.xml clean install -DskipTests

# Build the service
WORKDIR /app/media-service
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/media-service/target/*.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]
