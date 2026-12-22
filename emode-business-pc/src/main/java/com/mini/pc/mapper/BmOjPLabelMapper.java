package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.entity.pc.BmOjPLabel;
import com.mini.pojo.model.vo.pc.BmOjLabelSimpleVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/21 10:32
 */
public interface BmOjPLabelMapper extends BaseMapper<BmOjPLabel> {

    int batchSave(@Param("list") List<BmOjPLabel> bmOjPLabelList);

    List<BmOjLabelSimpleVo> selectByProblemId(Long problemId);
}
