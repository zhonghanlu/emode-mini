#!/bin/bash
## 服务配置
SERVICE_DIR=$(cd "$(dirname "$0")" && pwd)
SERVICE_NAME=emode-app
JAR_NAME=$SERVICE_NAME\.jar
PID=$SERVICE_NAME\.pid

## 可通过环境变量覆盖
JAVA_BIN=${JAVA_BIN:-java}
JVM_XMS=${JVM_XMS:-512m}
JVM_XMX=${JVM_XMX:-1024m}
JAVA_OPTS=${JAVA_OPTS:-}
LOG_DIR=${LOG_DIR:-$SERVICE_DIR/logs}
GC_LOG=${GC_LOG:-$LOG_DIR/gc.log}
HEAP_DUMP_PATH=${HEAP_DUMP_PATH:-$LOG_DIR/heapdump.hprof}

cd "$SERVICE_DIR"

## 读取 JDK 主版本号（如 1.8.0_442 -> 8，17.0.9 -> 17）
get_java_major_version() {
    local version
    version=$("$JAVA_BIN" -version 2>&1 | awk -F'"' '/version/ {print $2}')
    if [ -z "$version" ]; then
        return
    fi
    case "$version" in
        1.*) echo "$version" | awk -F'.' '{print $2}' ;;
        *) echo "$version" | awk -F'.' '{print $1}' ;;
    esac
}

## 按 JDK 版本组装 JVM 参数：统一使用 G1GC，GC 日志参数区分 JDK 8 与 JDK 9+
build_jvm_opts() {
    local java_major=$1
    local opts=(
        "-Xms$JVM_XMS"
        "-Xmx$JVM_XMX"
        "-XX:MetaspaceSize=128m"
        "-XX:MaxMetaspaceSize=256m"
        "-XX:+UseG1GC"
        "-XX:MaxGCPauseMillis=200"
        "-XX:+HeapDumpOnOutOfMemoryError"
        "-XX:HeapDumpPath=$HEAP_DUMP_PATH"
    )
    if [ -n "$java_major" ] && [ "$java_major" -ge 9 ] 2>/dev/null; then
        opts+=("-Xlog:gc*:file=$GC_LOG:time,uptime,level,tags:filecount=5,filesize=20M")
    else
        opts+=(
            "-Xloggc:$GC_LOG"
            "-XX:+PrintGCDetails"
            "-XX:+PrintGCDateStamps"
            "-XX:+UseGCLogFileRotation"
            "-XX:NumberOfGCLogFiles=5"
            "-XX:GCLogFileSize=20M"
        )
    fi
    printf '%s\n' "${opts[@]}"
}

start() {
    if [ -f "$SERVICE_DIR/$PID" ] && kill -0 "$(cat "$SERVICE_DIR/$PID")" 2>/dev/null; then
        echo "=== $SERVICE_NAME is already running, pid: $(cat "$SERVICE_DIR/$PID")"
        return
    fi
    if [ ! -f "$SERVICE_DIR/$JAR_NAME" ]; then
        echo "=== $JAR_NAME not found in $SERVICE_DIR"
        return 1
    fi
    if ! command -v "$JAVA_BIN" > /dev/null 2>&1; then
        echo "=== java command not found: $JAVA_BIN"
        return 1
    fi

    mkdir -p "$LOG_DIR"
    local java_major
    java_major=$(get_java_major_version)
    echo "=== start $SERVICE_NAME, jdk major version: ${java_major:-unknown}"

    nohup "$JAVA_BIN" $(build_jvm_opts "$java_major") $JAVA_OPTS \
        -jar "$JAR_NAME" > "$LOG_DIR/$SERVICE_NAME.out" 2>&1 &
    echo $! > "$SERVICE_DIR/$PID"
    echo "=== start $SERVICE_NAME, pid: $(cat "$SERVICE_DIR/$PID")"
}

stop() {
    if [ -f "$SERVICE_DIR/$PID" ]; then
        local pid
        pid=$(cat "$SERVICE_DIR/$PID")
        if kill "$pid" 2>/dev/null; then
            echo "=== stop $SERVICE_NAME, pid: $pid"
        fi
        rm -f "$SERVICE_DIR/$PID"
    else
        echo "=== $SERVICE_NAME pid file not exists"
    fi
    echo "=== stop $SERVICE_NAME"

    sleep 5
    local P_ID
    P_ID=$(ps -ef | grep "$SERVICE_NAME" | grep -v grep | grep -v "$0" | awk '{print $2}')
    if [ -z "$P_ID" ]; then
        echo "=== $SERVICE_NAME process not exists or stop success"
    else
        echo "=== $SERVICE_NAME process pid is:$P_ID"
        echo "=== begin kill $SERVICE_NAME process, pid is:$P_ID"
        kill -9 $P_ID
    fi
}

case "$1" in

    start)
        start
        ;;

    stop)
        stop
        ;;

    restart)
        stop
        sleep 2
        start
        echo "=== restart $SERVICE_NAME"
        ;;

    *)
        echo "-------------------------------------"
        echo ""
        echo "项目地址： ${SERVICE_DIR}/${JAR_NAME}"
        echo ""
        echo "你可以使用如下参数进行操作"
        echo "start  -启动当前项目"
        echo "stop  -停止当前项目"
        echo "restart -重启当前项目"
        echo ""
        echo "可通过环境变量覆盖：JAVA_BIN、JVM_XMS、JVM_XMX、JAVA_OPTS、LOG_DIR、GC_LOG、HEAP_DUMP_PATH"
        echo "-------------------------------------"
        ;;

esac
exit 0
