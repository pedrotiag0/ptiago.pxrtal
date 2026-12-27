FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /src
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -B -ntp -q dependency:go-offline
COPY src src
ARG VERSION=0.0.1-SNAPSHOT
RUN ./mvnw -B -ntp -q package -DskipTests -Drevision="$VERSION" && mv target/*.jar app.jar

FROM eclipse-temurin:25-jre-alpine
RUN apk upgrade --no-cache
WORKDIR /app
COPY --from=build /src/app.jar .
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
