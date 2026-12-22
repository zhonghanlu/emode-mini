package com.emode.base.mapperstruct;

import com.emode.base.entity.SysConfig;
import com.emode.base.model.dto.SysConfigDTO;
import com.emode.base.model.edit.SysConfigEdit;
import com.emode.base.model.request.SysConfigRequest;
import com.emode.base.model.vo.SysConfigVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zhl
 * @create 2024/7/31 14:05
 */
@Mapper
public interface SysConfigStructMapper {

    SysConfigStructMapper INSTANCE = Mappers.getMapper(SysConfigStructMapper.class);

    /**
     * dto2entity
     */
    SysConfig dto2Entity(SysConfigDTO dto);

    /**
     * dto2vo
     */
    SysConfigVo dto2Vo(SysConfigDTO dto);

    /**
     * req2dto
     */
    SysConfigDTO req2Dto(SysConfigRequest req);

    /**
     * edit2dto
     */
    SysConfigDTO req2Edit(SysConfigEdit edit);

    /**
     * entity2Dto
     */
    SysConfigDTO entity2Dto(SysConfig entity);
}
