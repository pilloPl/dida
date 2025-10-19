# Multi-stage build dla Spring Boot
FROM maven:3.9.5-eclipse-temurin-21-alpine AS build

# Ustaw katalog roboczy
WORKDIR /app

# Skopiuj pliki Maven
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

# Pobierz zależności (cache layer)
RUN ./mvnw dependency:go-offline -B

# Skopiuj kod źródłowy
COPY src ./src

# Zbuduj aplikację
RUN ./mvnw clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine

# Zainstaluj curl dla healthcheck
RUN apk add --no-cache curl

# Ustaw katalog roboczy
WORKDIR /app

# Skopiuj zbudowany JAR z poprzedniego stage
COPY --from=build /app/target/*.jar app.jar

# Skopiuj pliki statyczne (jeśli są potrzebne)
COPY src/main/resources/static ./static

# Expose port
EXPOSE 8080

# Healthcheck
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# Uruchom aplikację
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
