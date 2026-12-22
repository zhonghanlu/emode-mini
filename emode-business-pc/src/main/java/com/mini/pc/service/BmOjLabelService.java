package com.mini.pc.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmOjLabel;
import com.mini.pojo.model.dto.pc.BmOjLabelDTO;
import com.mini.pojo.model.edit.pc.BmOjLabelEdit;
import com.mini.pojo.model.query.pc.BmOjLabelQuery;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 题目标签值 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
public interface BmOjLabelService extends IService<BmOjLabel> {

    BmOjLabel selectById(Long problemLabelId);

    /**
     * 根据id集合查询
     */
    List<BmOjLabel> selectByIdList(List<Long> problemLabelIdList);

    /**
     * 分页查询
     */
    IPage<BmOjLabelDTO> selectPage(BmOjLabelQuery query);

    /**
     * 新增
     */
    void add(BmOjLabelDTO bmOjLabelDTO);

    /**
     * 删除
     */
    void del(Long labelId);

    /**
     * 修改
     */
    void update(BmOjLabelEdit edit);

    /**
     * 根据id集合查询
     */
    Map<Long, BmOjLabelDTO> selectMapByIdList(List<Long> labelIdList);

    /**
     * 根据分类id查询标签集合
     */
    List<BmOjLabelDTO> labelList(Long categoryId);
}
