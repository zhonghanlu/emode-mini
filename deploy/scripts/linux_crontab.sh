# 编辑当前用户的crontab
crontab -e

# 或者编辑系统级crontab（需要root权限）
sudo crontab -e

#开机自启动任务
@reboot /bin/sh /usr/local/emode-edu/monitor.sh
#每分钟执行一次监控脚本
* * * * * /bin/sh /usr/local/emode-edu/monitor.sh
