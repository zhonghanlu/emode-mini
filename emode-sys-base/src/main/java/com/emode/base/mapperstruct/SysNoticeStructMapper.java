package com.emode.base.mapperstruct;

import com.emode.base.entity.SysNotice;
import com.emode.base.model.dto.SysNoticeDTO;
import com.emode.base.model.request.SysNoticeRequest;
import com.emode.base.model.vo.SysNoticeDetailVo;
import com.emode.base.model.vo.SysNoticeVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zhl
 * @create 2024/7/18 15:32
 */
@Mapper
public interface SysNoticeStructMapper {

    SysNoticeStructMapper INSTANCE = Mappers.getMapper(SysNoticeStructMapper.class);

    /**
     * dto2entity
     */
    SysNotice dto2Entity(SysNoticeDTO sysNoticeDTO);

    /**
     * entity2dto
     */
    SysNoticeDTO entity2Dto(SysNotice sysNotice);

    /**
     * req2dto
     */
    SysNoticeDTO request2Dto(SysNoticeRequest request);

    /**
     * dto2vo
     */
    SysNoticeVo dto2vo(SysNoticeDTO dto);

    /**
     * dto2Detail
     */
    SysNoticeDetailVo dto2Detail(SysNoticeDTO dto);
}
