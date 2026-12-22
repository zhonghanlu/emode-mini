package com.mini.pc.mapper;

import com.mini.pojo.entity.pc.BmOjTpItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 试卷从表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjTpItemMapper extends BaseMapper<BmOjTpItem> {

    int batchSave(@Param("list") List<BmOjTpItem> bmOjTpItemList);
}
