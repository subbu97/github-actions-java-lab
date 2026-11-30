# ---- Build stage: compile and package with Maven ----
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /build

# Download dependencies first so they are cached between builds
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
# Tests run in CI; skip them here to keep the image build fast
RUN mvn -B -q package -DskipTests \
 && mvn -B -q dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/lib \
 && mv target/github-actions-java-lab-*.jar target/app.jar

# ---- Runtime stage: small JRE-only image ----
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system --no-create-home appuser
COPY --from=build /build/target/app.jar ./app.jar
COPY --from=build /build/target/lib ./lib
USER appuser

# Main class is the CMD, so it can be overridden: docker run <image> HelloWorld
ENTRYPOINT ["java", "-cp", "/app/app.jar:/app/lib/*"]
CMD ["WorldClock"]
