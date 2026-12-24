# syntax=docker/dockerfile:1

# 构建阶段：Maven + JDK 8
FROM maven:3.9-eclipse-temurin-8 AS builder
WORKDIR /build

COPY . .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -DskipTests clean package

# 运行阶段：JRE 8
FROM eclipse-temurin:8-jre-jammy
ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms512m -Xmx1024m"
WORKDIR /app

RUN groupadd --system emode \
    && useradd --system --gid emode --home-dir /app --shell /usr/sbin/nologin emode \
    && mkdir -p /app/logs \
    && chown -R emode:emode /app

COPY --from=builder --chown=emode:emode /build/emode-app/target/emode-app.jar /app/emode-app.jar

USER emode
EXPOSE 18099

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/emode-app.jar"]
