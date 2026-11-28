
FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/*.war app.war

EXPOSE 8001

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8001} -jar app.war"]
