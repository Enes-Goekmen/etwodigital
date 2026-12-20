FROM node:22-bookworm-slim AS frontend
WORKDIR /build
COPY etwodigital-gui/package.json etwodigital-gui/package-lock.json ./
RUN npm ci
COPY etwodigital-gui/ ./
RUN npm run build

FROM maven:3.10.2-eclipse-temurin-25-noble AS backend
WORKDIR /build
COPY etwodigital-core/pom.xml ./
COPY etwodigital-core/src/ ./src/
COPY --from=frontend /build/dist/ ./src/main/resources/static/
RUN mvn -B -ntp package

FROM eclipse-temurin:25-jre-noble
WORKDIR /app
COPY --from=backend /build/target/etwodigital-core-*.jar ./app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

