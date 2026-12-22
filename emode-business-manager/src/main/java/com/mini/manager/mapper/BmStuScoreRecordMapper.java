package com.mini.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.entity.course.BmStuScoreRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 学生积分记录表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2026-03-17
 */
public interface BmStuScoreRecordMapper extends BaseMapper<BmStuScoreRecord> {

    int batchInsert(@Param("entityList") List<BmStuScoreRecord> bmStuScoreRecordList);
}
