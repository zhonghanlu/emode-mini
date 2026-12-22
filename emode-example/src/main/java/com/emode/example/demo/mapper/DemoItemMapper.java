package com.emode.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.emode.example.demo.entity.DemoItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * CRUD 模板示例 Mapper
 */
@Mapper
public interface DemoItemMapper extends BaseMapper<DemoItem> {
}
