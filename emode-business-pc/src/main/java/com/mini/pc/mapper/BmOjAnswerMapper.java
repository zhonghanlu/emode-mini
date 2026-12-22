package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.entity.pc.BmOjAnswer;
import com.mini.pojo.model.vo.pc.BmOjAnswerDetailVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 单选、多选、判断答案表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
public interface BmOjAnswerMapper extends BaseMapper<BmOjAnswer> {

    int batchSave(@Param("list") List<BmOjAnswer> bmOjAnswerList);

    List<BmOjAnswerDetailVo> selectByProblemId(Long problemId);
}
