package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.entity.pc.BmOjPOption;
import com.mini.pojo.model.vo.pc.BmOjOptionDetailVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 单选、多选、判断选项表
 * Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjPOptionMapper extends BaseMapper<BmOjPOption> {

    int batchSave(@Param("list") List<BmOjPOption> bmOjPOptionList);

    List<BmOjOptionDetailVo> selectByProblemId(Long problemId);
}
