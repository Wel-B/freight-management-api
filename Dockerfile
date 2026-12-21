FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests

FROM eclipse-temurin:21-jre
RUN useradd --system --uid 1001 --create-home appuser \
    && mkdir -p /data/uploads \
    && chown -R appuser /data
WORKDIR /app
COPY --from=build /app/target/app.jar app.jar
USER appuser
ENV SPRING_PROFILES_ACTIVE=prod \
    APP_UPLOAD_DIR=/data/uploads \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
VOLUME /data/uploads
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
