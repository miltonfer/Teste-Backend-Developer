FROM openjdk:21-jdk-slim as builder

RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY pom.xml .
COPY src/main/resources/application.properties src/main/resources/

RUN mvn dependency:resolve

COPY src ./src

RUN mvn clean package -DskipTests

FROM openjdk:21-jre-slim

LABEL maintainer="Milton <milton@backend.com>"
LABEL description="Sistema de Gerenciamento de Estacionamento - Spring Boot"
LABEL version="2.0.0"

RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

RUN addgroup --system spring && adduser --system --group spring

WORKDIR /app

COPY --from=builder /app/target/teste-backend-developer-milton-1.0.0.jar app.jar

RUN mkdir -p /app/logs && chown -R spring:spring /app

USER spring

EXPOSE 3000

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:3003/actuator/health || exit 1

ENV JAVA_OPTS="-Xmx512m -Xms256m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
