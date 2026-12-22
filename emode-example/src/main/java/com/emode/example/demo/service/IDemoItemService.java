package com.emode.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.example.demo.model.dto.DemoItemDTO;
import com.emode.example.demo.model.query.DemoItemQuery;

/**
 * CRUD 模板示例服务接口
 */
public interface IDemoItemService {

    /**
     * 新增
     */
    void insert(DemoItemDTO dto);

    /**
     * 修改
     */
    void update(DemoItemDTO dto);

    /**
     * 逻辑删除
     */
    void del(long id);

    /**
     * 分页查询
     */
    IPage<DemoItemDTO> selectPage(DemoItemQuery query);

    /**
     * 详情
     */
    DemoItemDTO getById(long id);
}
