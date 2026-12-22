package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mini.pojo.entity.pc.BmOjLabel;
import com.mini.pojo.model.dto.pc.BmOjLabelDTO;
import com.mini.pojo.model.query.pc.BmOjLabelQuery;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 题目标签值 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
public interface BmOjLabelMapper extends BaseMapper<BmOjLabel> {

    IPage<BmOjLabelDTO> page(@Param("query") BmOjLabelQuery query, Page<BmOjLabelDTO> build);
}
