FROM node:22-alpine AS ui
WORKDIR /app
COPY frontend/ .
RUN npm install && npm run build
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY backend/ .
COPY --from=ui /app/dist/ src/main/resources/static/
RUN mvn -B package
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/socialhub-0.1.0.jar app.jar
USER 10001
ENTRYPOINT ["java","-jar","app.jar"]
