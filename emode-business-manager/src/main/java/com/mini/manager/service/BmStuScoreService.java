package com.mini.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.course.BmStuScore;

import java.util.List;

/**
 * <p>
 * 学生积分表
 * 服务类
 * </p>
 *
 * @author zhl
 * @since 2026-03-17
 */
public interface BmStuScoreService extends IService<BmStuScore> {

    /**
     * 批量更新学生积分
     *
     * @param stuIdList 学生 id 集合
     * @param score     积分
     * @return 成功/失败
     */
    int batchUpdateScore(List<Long> stuIdList, Long score);

    /**
     * 查询用户积分
     *
     * @param studentId 用户 id
     * @return 积分
     */
    long selectUserScore(Long studentId);
}
