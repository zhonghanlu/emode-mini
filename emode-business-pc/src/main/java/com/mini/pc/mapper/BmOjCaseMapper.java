package com.mini.pc.mapper;

import com.mini.pojo.entity.pc.BmOjCase;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 测试用例表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
public interface BmOjCaseMapper extends BaseMapper<BmOjCase> {

    int batchSave(@Param("list") List<BmOjCase> bmOjCaseList);
}
