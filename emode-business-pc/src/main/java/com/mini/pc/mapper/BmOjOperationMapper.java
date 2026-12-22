package com.mini.pc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.entity.pc.BmOjOperation;
import com.mini.pojo.model.dto.pc.BmOjOperationDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 编程题目详情 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
public interface BmOjOperationMapper extends BaseMapper<BmOjOperation> {

    int updateInfo(BmOjOperation bmOjOperation);

    int batchSave(@Param("list") List<BmOjOperationDTO> bmOjOperationDTOList);
}
