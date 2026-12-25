FROM eclipse-temurin:17-jdk AS build
WORKDIR /project
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /project/target/platform-1.0.0.jar platform.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "platform.jar"]
