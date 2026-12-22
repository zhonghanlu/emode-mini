package com.mini.web.runner;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.queue.RedisDelayedQueueListener;
import com.mini.common.utils.redis.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBlockingQueue;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * redis 延时队列初始化
 *
 * @author zhonghanlu
 * @date 2025年5月26日14:51:05
 * @desc 集群环境尽量不要使用 TODO
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisDelayedQueueInit implements ApplicationRunner {

    private final RedisDelayedQueueListener<String> redisDelayedQueueListener;

    /**
     * 启动线程获取队列
     *
     * @param queueName                 队列名称
     * @param redisDelayedQueueListener 任务回调监听
     */
    private <T> void startThread(String queueName, RedisDelayedQueueListener<String> redisDelayedQueueListener) {
        RBlockingQueue<T> blockingFairQueue = RedisUtils.getClient().getBlockingQueue(queueName);
        // 由于此线程需要常驻，可以新建线程，不用交给线程池管理
        Thread thread = new Thread(() -> {
            log.info("启动监听队列线程" + queueName);
            while (true) {
                try {
                    T t = blockingFairQueue.take();
                    log.info("监听队列线程{},获取到值:{}", queueName, t);
                    redisDelayedQueueListener.invoke(t.toString());
                } catch (InterruptedException e) {
                    throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "监听队列线程异常");
                }
            }
        });
        thread.setName(queueName);
        thread.start();
    }

    @Override
    public void run(ApplicationArguments args) {
        startThread(redisDelayedQueueListener.getClass().getName(), redisDelayedQueueListener);
    }
}
