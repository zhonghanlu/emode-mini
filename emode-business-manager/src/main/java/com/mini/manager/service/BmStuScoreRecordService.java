package com.mini.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.course.BmStuScoreRecord;

import java.util.List;

/**
 * <p>
 * 学生积分记录表 服务类
 * </p>
 *
 * @author zhl
 * @since 2026-03-17
 */
public interface BmStuScoreRecordService extends IService<BmStuScoreRecord> {

    /**
     * 批量更新学生积分
     *
     * @param stuIdList 学生 id 集合
     * @param score 积分
     * @return 成功/失败
     */
    int batchInsertScore(List<Long> stuIdList,String reason, Long score);

}
