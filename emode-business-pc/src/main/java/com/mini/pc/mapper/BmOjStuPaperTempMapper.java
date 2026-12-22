package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.entity.pc.BmOjStuPaperTemp;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户试卷草稿表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-05-12
 */
public interface BmOjStuPaperTempMapper extends BaseMapper<BmOjStuPaperTemp> {

    int batchSave(@Param("list") List<BmOjStuPaperTemp> bmOjStuPaperTempList);
}
