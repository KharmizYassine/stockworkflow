# ---------- Étape 1 : COMPILATION (image lourde avec Maven + JDK) ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# On copie d'abord pom.xml seul : Docker met en cache les dépendances tant que le pom ne change pas
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Étape 2 : EXÉCUTION (image légère avec JRE seulement) ----------
FROM eclipse-temurin:21-jre-alpine
LABEL org.opencontainers.image.source="https://github.com/KharmizYassine/stockworkflow"

WORKDIR /app
# Ne pas lancer l'application en root
RUN apk upgrade --no-cache \
    && addgroup -S spring \
    && adduser -S spring -G spring
COPY --from=build /app/target/*.jar app.jar
USER spring
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
