# first stage Build
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN sh ./mvnw -B dependency:go-offline

COPY src src
RUN sh ./mvnw -B package -DskipTests

# second stage Runtime
FROM eclipse-temurin:21-jre
RUN useradd --system --uid 10001 spring
WORKDIR /app
COPY --from=build /src/target/*.jar app.jar
USER 10001
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]