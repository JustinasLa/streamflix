FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml checkstyle.xml ./
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress package

FROM eclipse-temurin:21-jre-noble
WORKDIR /app
COPY --from=build /build/target/streamflix-api.jar .
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "streamflix-api.jar"]
