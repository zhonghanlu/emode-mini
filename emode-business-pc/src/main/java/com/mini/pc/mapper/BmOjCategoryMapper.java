package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mini.pojo.entity.pc.BmOjCategory;
import com.mini.pojo.model.dto.pc.BmOjCategoryDTO;
import com.mini.pojo.model.query.pc.BmOjCategoryQuery;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 题目的分类标签 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
public interface BmOjCategoryMapper extends BaseMapper<BmOjCategory> {

    IPage<BmOjCategoryDTO> page(@Param("query") BmOjCategoryQuery query, Page<BmOjCategoryDTO> build);
}
