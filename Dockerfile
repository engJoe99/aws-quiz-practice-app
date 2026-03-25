# syntax=docker/dockerfile:1.7

# Stage 1: Build Angular frontend
FROM node:20-bookworm AS frontend-build
WORKDIR /frontend
COPY frontend/quiz-ui/package*.json ./
RUN npm install
COPY frontend/quiz-ui/ ./
RUN npm run build

# Stage 2: Build Spring Boot backend and embed frontend assets in static/
FROM maven:3.9.9-eclipse-temurin-17 AS backend-build
WORKDIR /build
COPY pom.xml ./
COPY mvnw ./
COPY .mvn ./.mvn
COPY src ./src
RUN chmod +x mvnw
RUN rm -rf src/main/resources/static/*
COPY --from=frontend-build /frontend/dist/quiz-ui/ ./src/main/resources/static/
RUN ./mvnw -DskipTests package

# Stage 3: Single runtime image with MySQL + Spring Boot app
FROM ubuntu:22.04
ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update && \
    apt-get install -y --no-install-recommends \
      openjdk-17-jre-headless \
      mysql-server \
      ca-certificates \
      bash && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=backend-build /build/target/awsQS-0.0.1-SNAPSHOT.jar /app/app.jar
COPY start.sh /start.sh
RUN chmod +x /start.sh

EXPOSE 8080
ENTRYPOINT ["/start.sh"]

