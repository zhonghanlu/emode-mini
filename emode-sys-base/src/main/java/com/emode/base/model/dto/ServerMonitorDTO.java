package com.emode.base.model.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 服务器监控信息
 *
 * @author zhl
 */
@Data
public class ServerMonitorDTO {

    /**
     * 主机名
     */
    private String hostName;
    /**
     * 主机IP
     */
    private String hostIp;
    /**
     * 操作系统名称
     */
    private String osName;
    /**
     * 操作系统架构
     */
    private String osArch;
    /**
     * 操作系统版本
     */
    private String osVersion;
    /**
     * Java 版本
     */
    private String javaVersion;
    /**
     * Java 厂商
     */
    private String javaVendor;
    /**
     * JVM 名称
     */
    private String jvmName;
    /**
     * CPU 核心数
     */
    private Integer cpuCount;
    /**
     * 系统 CPU 使用率（百分比）
     */
    private Double systemCpuUsage;
    /**
     * 进程 CPU 使用率（百分比）
     */
    private Double processCpuUsage;
    /**
     * JVM 已分配内存（字节）
     */
    private Long jvmTotalMemory;
    /**
     * JVM 已使用内存（字节）
     */
    private Long jvmUsedMemory;
    /**
     * JVM 空闲内存（字节）
     */
    private Long jvmFreeMemory;
    /**
     * JVM 最大可用内存（字节）
     */
    private Long jvmMaxMemory;
    /**
     * 活跃线程数
     */
    private Integer liveThreadCount;
    /**
     * JVM 启动时间
     */
    private LocalDateTime jvmStartTime;
    /**
     * JVM 运行时长（毫秒）
     */
    private Long jvmUptime;
    /**
     * 磁盘总空间（字节）
     */
    private Long diskTotal;
    /**
     * 磁盘可用空间（字节）
     */
    private Long diskUsable;
    /**
     * Redis 连接状态
     */
    private Boolean redisConnected;
}
