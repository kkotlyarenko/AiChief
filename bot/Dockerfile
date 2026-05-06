FROM gradle:jdk25-corretto AS builder

WORKDIR /app

COPY build.gradle.kts settings.gradle.kts gradlew ./
COPY gradle gradle

RUN ./gradlew dependencies --no-daemon

COPY . .

RUN ./gradlew shadowJar -x test --no-daemon

FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar


ENTRYPOINT ["java", "-jar", "app.jar"]
