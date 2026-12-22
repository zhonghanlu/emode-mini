package com.emode.plugin.ai.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * IP黑名单服务
 * 单机内存形式
 *
 * @author zhl
 */
@Slf4j
@Service
public class IpBlackListService {

    // 黑名单列表
    private Set<String> blackList = Collections.synchronizedSet(new HashSet<>());

    // 请求计数器 (IP -> 请求次数)
    private Map<String, AtomicInteger> requestCount = new ConcurrentHashMap<>();

    // 时间窗口计数器 (IP -> 时间窗口)
    private Map<String, Long> timeWindow = new ConcurrentHashMap<>();

    // 共享调度器，避免每次拉黑都新建线程池
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "ip-blacklist-cleaner");
        t.setDaemon(true);
        return t;
    });

    // 配置参数
    private static final int MAX_REQUESTS = 10;  // 最大请求次数
    private static final long TIME_WINDOW = 60000; // 时间窗口(毫秒)
    private static final long BLACKLIST_DURATION = 3600000; // 黑名单持续时间(毫秒)

    /**
     * 检查IP是否被封禁
     */
    public boolean isIpBlocked(String ip) {
        return blackList.contains(ip);
    }

    /**
     * 记录请求并检查是否需要封禁
     */
    public boolean checkAndRecordRequest(String ip) {
        long currentTime = System.currentTimeMillis();

        // 检查是否在时间窗口内
        Long windowStart = timeWindow.get(ip);
        if (windowStart == null || (currentTime - windowStart) > TIME_WINDOW) {
            // 重置计数器和时间窗口
            timeWindow.put(ip, currentTime);
            requestCount.put(ip, new AtomicInteger(1));
            return false;
        }

        // 增加请求计数
        AtomicInteger count = requestCount.computeIfAbsent(ip, k -> new AtomicInteger(0));

        int currentCount = count.incrementAndGet();

        // 超过阈值，加入黑名单
        if (currentCount > MAX_REQUESTS) {
            addToBlackList(ip);
            return true;
        }

        return false;
    }

    /**
     * 将IP加入黑名单
     */
    public synchronized void addToBlackList(String ip) {
        if (blackList.add(ip)) {
            log.warn("IP {} added to blacklist due to excessive invalid requests", ip);

            // 定时移除黑名单
            scheduler.schedule(() -> removeFromBlackList(ip), BLACKLIST_DURATION, TimeUnit.MILLISECONDS);
        }
    }

    @javax.annotation.PreDestroy
    public void destroy() {
        scheduler.shutdownNow();
    }

    /**
     * 从黑名单移除IP
     */
    public void removeFromBlackList(String ip) {
        blackList.remove(ip);
        requestCount.remove(ip);
        timeWindow.remove(ip);
        log.info("IP {} removed from blacklist", ip);
    }

    /**
     * 获取黑名单列表
     */
    public Set<String> getBlackList() {
        return new HashSet<>(blackList);
    }

    /**
     * 手动添加IP到黑名单
     */
    public void manualAddToBlackList(String ip) {
        blackList.add(ip);
    }

    /**
     * 手动从黑名单移除IP
     */
    public void manualRemoveFromBlackList(String ip) {
        blackList.remove(ip);
        requestCount.remove(ip);
        timeWindow.remove(ip);
    }
}
