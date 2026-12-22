package com.mini.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.entity.course.BmStuScore;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 学生积分表
 * Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2026-03-17
 */
public interface BmStuScoreMapper extends BaseMapper<BmStuScore> {

    void batchInsert(@Param("stuScoreList") List<BmStuScore> bmStuScoreList);
}
