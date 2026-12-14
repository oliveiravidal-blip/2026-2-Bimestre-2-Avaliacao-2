# Etapa 1: Compilação
FROM gradle:8.7-jdk17 AS build

WORKDIR /app

COPY . .

RUN gradle --no-daemon installDist


# Etapa 2: Execução
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/build/install/jantar-filosofos /app

CMD ["/app/bin/jantar-filosofos"]
