#!/bin/sh

source /etc/profile

cd /usr/local/emode-server

# 检查主进程
procnum=`ps -ef|grep emode-app.jar|grep -v grep|wc -l`

if [ $procnum -eq 0 ]
then
    # 创建日志目录
    mkdir -p /usr/local/emode-server/monitor_logs

    # 记录重启日志
    echo `date +%Y-%m-%d` `date +%H:%M:%S` "Service not running, attempting restart" >>/usr/local/emode-server/monitor_logs/restart.log

    # 启动服务
    ./deploy.sh start

    # 等待几秒钟让服务启动
    sleep 60

    # 检查是否成功启动
    new_procnum=`ps -ef|grep emode-app.jar|grep -v grep|wc -l`
    if [ $new_procnum -gt 0 ]
    then
        echo `date +%Y-%m-%d` `date +%H:%M:%S` "Service restarted successfully, PID: $(ps -ef|grep emode-app.jar|grep -v grep|awk '{print $2}')" >>/usr/local/emode-server/monitor_logs/restart.log
    else
        echo `date +%Y-%m-%d` `date +%H:%M:%S` "Service restart failed" >>/usr/local/emode-server/monitor_logs/restart.log
    fi
else
    # 可选：记录服务正常运行状态
    echo `date +%Y-%m-%d` `date +%H:%M:%S` "Service running normally, PID count: $procnum" >>/usr/local/emode-server/monitor_logs/heartbeat.log
fi
