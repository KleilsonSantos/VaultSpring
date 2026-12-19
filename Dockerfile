# Etapa 1: Build com Maven
FROM maven:3.9.11-eclipse-temurin-25 AS builder
WORKDIR /app

# Copia somente os arquivos necessários para baixar dependências
COPY pom.xml .
COPY checkstyle.xml .
RUN mvn dependency:go-offline

# Copia o código fonte
COPY src ./src

# Compila a aplicação
RUN mvn clean package -DskipTests

# Etapa 2: Imagem final com apenas o JAR gerado
FROM eclipse-temurin:25-jre

ARG USER_ID="1001"
ARG GROUP_ID="1001"
RUN groupadd --gid $GROUP_ID appuser && \
    useradd --uid $USER_ID --gid $GROUP_ID -m appuser

WORKDIR /app
COPY --from=builder /app/target/app.jar app.jar


RUN chown -R appuser:appuser /app
USER appuser

EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
# Exec-form ENTRYPOINT does not expand ${SPRING_PROFILES_ACTIVE}. Spring Boot
# already maps that env var; a literal -Dspring.profiles.active=... would override
# it and skip profile-specific config (prod, hom, prod-vault).
ENTRYPOINT ["java", "-jar", "app.jar"]
