package com.mini.biz.oj;

import com.baomidou.lock.LockInfo;
import com.baomidou.lock.LockTemplate;
import com.baomidou.lock.executor.RedissonLockExecutor;
import com.mini.common.constant.RedisConstant;
import com.mini.common.enums.str.SubmitStatus;
import com.mini.common.utils.bean.SpringBean;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.oj.judge.param.JudgeContext;
import com.mini.pc.service.BmOjSubmitService;
import com.mini.pojo.model.dto.pc.BmOjSubmitDTO;
import com.mini.pojo.model.vo.pc.BmOJSubmitOperateVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class OJQueueListener {

    private RTopic topic;

    private static RedissonClient client = SpringBean.getBean(RedissonClient.class);

    private final BmOjSubmitService bmOjSubmitService;

    private final BmOjExecService bmOjExecService;

    // 线程池
    private final ThreadPoolExecutor runCodeThreadPool = new ThreadPoolExecutor(
            5,   //coreSize
            100,             //MaxSize
            120,             //120
            TimeUnit.MINUTES,
            new ArrayBlockingQueue<>(90),          //指定一种队列 （有界队列）
            new ThreadPoolExecutor.DiscardOldestPolicy()               //可以使用默认拒绝策略
    );


    @PostConstruct
    private void init() {
        topic = client.getTopic(RedisConstant.OJ_JUDGE_THE_TOPIC);
        subscribeToChannel();
    }

    // 订阅主题处理消息
    public void subscribeToChannel() {
        // 开始订阅
        topic.countSubscribers();
        topic.addListener(JudgeContext.class, (channel, message) -> {
            // 前置基础信息校验
            Long bmSubmitId = message.getBmSubmitId();
            if (Objects.nonNull(bmSubmitId) && 0L != bmSubmitId) {
                BmOjSubmitDTO bmOjSubmitDTO = bmOjSubmitService.selectById(bmSubmitId);
                if (Objects.isNull(bmOjSubmitDTO)) {
                    log.error("{} 获取提交信息失败", message.getUniqueId());
                    // 可能存在数据库还未保存上的情况，再次重回队列，增加重试次数
                    String retryKey = RedisConstant.OJ_JUDGE_THE_TOPIC_RETRY_COUNT + message.getUniqueId();
                    long count = RedisUtils.incrAtomicValue(retryKey);
                    RedisUtils.publish(RedisConstant.OJ_JUDGE_THE_TOPIC, message);
                    if (count > 5) {
                        log.error("{} 获取提交信息失败，已超过最大重试次数", message.getUniqueId());
                        RedisUtils.deleteObject(retryKey);
                        return;
                    }
                    return;
                }
                if (!bmOjSubmitDTO.getStatus().equals(SubmitStatus.STATUS_PENDING)) {
                    log.error("{} 提交状态不是待处理状态", message.getUniqueId());
                    return;
                }
            }

            // 键入缓存
            BmOJSubmitOperateVo bmOJSubmitOperateVo = new BmOJSubmitOperateVo();
            bmOJSubmitOperateVo.setStatus(SubmitStatus.STATUS_PENDING);
            RedisUtils.setCacheObject(RedisConstant.OJ_JUDGE_PROBLEM_DETAIL + message.getUniqueId(), bmOJSubmitOperateVo, Duration.ofMinutes(20));

            // 运行代码
            runCodeThreadPool.execute(() -> bmOjExecService.run(message));
        });
    }

}
