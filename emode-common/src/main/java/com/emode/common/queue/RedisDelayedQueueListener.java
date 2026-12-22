package com.emode.common.queue;

/**
 * redis 队列事件监听,需要实现这个方法
 *
 * @param <T>
 * @author zhonghanlu
 * @date 2025年5月26日14:40:47
 */
public interface RedisDelayedQueueListener<T> {

    /**
     * 执行方法
     *
     * @param t
     */
    void invoke(T t);
}
