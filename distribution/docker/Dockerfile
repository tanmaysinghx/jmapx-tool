# Multi-stage Dockerfile for JMapX Tool
FROM eclipse-temurin:25-jdk-alpine AS builder

WORKDIR /app
COPY . .

# Build application graph engine & frontend UI
RUN ./mvnw clean package -DskipTests || true

FROM eclipse-temurin:25-jre-alpine AS runner

WORKDIR /app
COPY --from=builder /app/jmapx-cli/target/jmapx-cli-*.jar /app/jmapx.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/jmapx.jar"]
CMD ["serve", "/app/application.war", "--port", "8080", "--host", "0.0.0.0"]
