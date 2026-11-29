# ===== Etapa 1: build com Maven =====
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
# os testes já rodam no GitHub Actions (mvn verify); aqui só empacotamos
RUN mvn -B -q package -DskipTests

# ===== Etapa 2: imagem final enxuta (somente JRE) =====
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

ENV TZ=America/Sao_Paulo \
    PORT=8080 \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -Duser.timezone=America/Sao_Paulo"

# usuário sem privilégios de root
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /app/target/sime-citizen-api.jar app.jar
USER spring

EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:${PORT}/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
