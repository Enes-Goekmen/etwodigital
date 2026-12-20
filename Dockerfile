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
COPY docker/maven-mirror.xml /build/maven-mirror.xml
RUN --mount=type=cache,target=/root/.m2/repository <<'BUILD'
#!/bin/bash
set -eo pipefail
if ! mvn -B -ntp package 2>&1 | tee /tmp/maven.log; then
    grep -Eiq 'HTTP Status: 429|status code: 429|429 Too Many Requests' /tmp/maven.log || exit 1
    echo "Maven Central rate limited this build. Retrying once via Google Cloud."
    mvn -B -ntp -U -s /build/maven-mirror.xml package
fi
BUILD

FROM eclipse-temurin:25-jre-noble
WORKDIR /app
COPY --from=backend /build/target/etwodigital-core-*.jar ./app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

