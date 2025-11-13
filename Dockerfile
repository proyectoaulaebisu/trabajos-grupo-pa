# ===== Etapa 1: Construcción con Maven (JDK 17) =====
FROM maven:3.9.2-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src

RUN mkdir -p src/main/resources/graphql-client && \
    touch src/main/resources/graphql-client/dummy.graphql

RUN mvn package -DskipTests

# ===== Etapa 2: Runtime con Java 21 full (con bash) =====
FROM eclipse-temurin:21-jdk AS runtime

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

COPY wait-for-it.sh .
RUN chmod +x wait-for-it.sh

EXPOSE 8081

ENTRYPOINT ["./wait-for-it.sh", "mysql-db:3306", "--", "java", "-jar", "app.jar"]
