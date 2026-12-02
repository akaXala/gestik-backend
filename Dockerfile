# --- Etapa 1: compilar el jar ---
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
# Capa cacheable: las dependencias solo se descargan si cambia el pom
RUN mvn -q -B dependency:go-offline
COPY src ./src
# Sin tests: el build no tiene base de datos ni variables de entorno
RUN mvn -q -B package -DskipTests

# --- Etapa 2: imagen final, solo el JRE ---
FROM eclipse-temurin:25-jre
WORKDIR /app
RUN groupadd -r gestik && useradd -r -g gestik gestik
COPY --from=build /app/target/*.jar app.jar
USER gestik
# La instancia gratuita de Render tiene 512 MB. Zona horaria de México porque Render corre en UTC
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -Duser.timezone=America/Mexico_City"
# Render inyecta PORT y la app lo lee (server.port=${PORT:8080})
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
