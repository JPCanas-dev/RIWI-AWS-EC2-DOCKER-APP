# Etapa 1: compilacion del JAR ejecutable con Maven y JDK 21
FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copia primero pom.xml y descarga solo las dependencias del proyecto (evita descargar plugins no usados)
COPY pom.xml .
RUN mvn dependency:resolve -B

# Copia el codigo fuente y genera el JAR sin repetir pruebas unitarias en el build de imagen
COPY src ./src
RUN mvn clean package -DskipTests -B

# Etapa 2: imagen ligera de ejecucion solo con JRE 21
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copia el JAR generado desde la etapa de compilacion
COPY --from=build /app/target/*.jar app.jar

# Expone el puerto 8080 de la aplicacion Spring Boot
EXPOSE 8080

# Verificacion periodica de salud del contenedor contra /api/health
HEALTHCHECK --interval=30s --timeout=5s --start-period=25s --retries=3 \
  CMD wget -qO- http://localhost:8080/api/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
