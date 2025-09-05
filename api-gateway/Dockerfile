FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Copy all the needed files to build the project
COPY pom.xml ./
COPY shared/ ./shared/
COPY api-gateway/ ./api-gateway/

# Install parent POM (in place without moving it)
WORKDIR /app
RUN cd api-gateway && chmod +x mvnw && ./mvnw -N -f ../pom.xml install

# Install shared module
RUN cd api-gateway && ./mvnw -f ../shared/pom.xml clean install -DskipTests

# Build the service
WORKDIR /app/api-gateway
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/api-gateway/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
