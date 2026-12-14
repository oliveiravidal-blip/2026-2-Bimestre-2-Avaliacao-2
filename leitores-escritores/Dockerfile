FROM gradle:8.7-jdk17 AS builder

WORKDIR /app

COPY . .

RUN gradle installDist --no-daemon

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=builder /app/build/install/leitores-escritores .

CMD ["./bin/leitores-escritores"]
