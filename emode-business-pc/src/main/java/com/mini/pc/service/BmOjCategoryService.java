package com.mini.pc.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjCategory;
import com.mini.pojo.model.dto.pc.BmOjCategoryDTO;
import com.mini.pojo.model.edit.pc.BmOjCategoryEdit;
import com.mini.pojo.model.query.pc.BmOjCategoryQuery;
import com.mini.pojo.model.vo.pc.BmOjCategoryVo;

import java.util.List;

/**
 * <p>
 * 题目的分类标签 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
public interface BmOjCategoryService extends IService<BmOjCategory> {

    /**
     * 详情
     */
    BmOjCategory selectById(Long problemCategoryId);

    /**
     * 新增
     */
    void add(BmOjCategoryDTO bmOjCategoryDTO);

    /**
     * 分页
     */
    IPage<BmOjCategoryDTO> selectPage(BmOjCategoryQuery query);

    /**
     * 删除
     */
    void del(Long categoryId);

    /**
     * 修改
     */
    void update(BmOjCategoryEdit edit);

    /**
     * 分类树
     */
    List<BmOjCategoryVo> tree();

}
