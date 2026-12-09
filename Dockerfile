FROM eclipse-temurin:25-jdk-alpine AS builder

WORKDIR /app

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src src
RUN ./mvnw package -DskipTests -B

FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

RUN apk --no-cache upgrade && \
    apk add --no-cache wget curl && \
    addgroup -S gameserver && adduser -S gameserver -G gameserver && \
    mkdir -p /app/data && chown -R gameserver:gameserver /app

COPY --from=builder --chown=gameserver:gameserver /app/target/gameserver-*.jar /app/app.jar

USER gameserver

ENV GAME_SERVER_WEBSOCKET_PORT=9000 \
    GAME_SERVER_WEBSOCKET_ENDPOINT=/game \
    MANAGEMENT_SERVER_PORT=9001 \
    JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.awt.headless=true -Dfile.encoding=UTF-8"

EXPOSE 9000 9001

HEALTHCHECK --interval=30s --timeout=3s --start-period=20s --retries=3 \
    CMD wget -qO- http://localhost:${MANAGEMENT_SERVER_PORT}/actuator/health | grep -q '"status":"UP"' || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar \"$@\"", "--"]
