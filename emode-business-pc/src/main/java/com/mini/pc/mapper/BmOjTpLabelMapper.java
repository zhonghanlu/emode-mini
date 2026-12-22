package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.entity.pc.BmOjTpLabel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 试卷标签关系表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-05-19
 */
public interface BmOjTpLabelMapper extends BaseMapper<BmOjTpLabel> {

    int batchSave(@Param("list") List<BmOjTpLabel> bmOjTpLabelList);
}
