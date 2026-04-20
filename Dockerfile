# ---- Build stage ----
FROM maven:3.9.9-eclipse-temurin-21-alpine AS build

WORKDIR /app

# Копируем pom.xml отдельно — слой кэшируется пока зависимости не меняются
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Копируем исходники и собираем jar без тестов
COPY src ./src
RUN mvn package -DskipTests -q

# ---- Runtime stage ----
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Создаём непривилегированного пользователя
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Копируем jar из build-стадии
COPY --from=build /app/target/*.jar app.jar

# Папка для логов
RUN mkdir -p logs && chown appuser:appgroup logs

USER appuser

EXPOSE 8092

ENTRYPOINT ["java", "-jar", "app.jar"]
