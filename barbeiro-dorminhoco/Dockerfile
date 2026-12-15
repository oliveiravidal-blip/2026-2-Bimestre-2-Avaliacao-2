# Etapa 1: compilação
FROM gradle:8.7-jdk17 AS build
WORKDIR /app
COPY build.gradle.kts settings.gradle.kts ./
COPY src ./src
RUN gradle installDist --no-daemon

# Etapa 2: execução
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/install/barbeiro-dorminhoco ./
CMD ["./bin/barbeiro-dorminhoco"]

#Para testar
#docker build -t barbeiro-dorminhoco .
#docker run --rm barbeiro-dorminhoco