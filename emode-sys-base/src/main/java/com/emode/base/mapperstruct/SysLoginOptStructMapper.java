package com.emode.base.mapperstruct;

import com.emode.base.model.dto.SysLoginOptInfoDTO;
import com.emode.base.model.vo.SysLoginOptVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zhl
 * @create 2024/7/18 15:32
 */
@Mapper
public interface SysLoginOptStructMapper {

    SysLoginOptStructMapper INSTANCE = Mappers.getMapper(SysLoginOptStructMapper.class);


    /**
     * dtoInfo2vo
     */
    SysLoginOptVo dto2vo(SysLoginOptInfoDTO dto);
}
