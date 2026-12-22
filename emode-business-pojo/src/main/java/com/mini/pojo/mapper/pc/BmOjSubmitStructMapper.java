package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjSubmit;
import com.mini.pojo.model.dto.pc.BmOjSubmitDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zhl
 * @create 2025/4/27 15:04
 */
@Mapper
public interface BmOjSubmitStructMapper {

    BmOjSubmitStructMapper INSTANCE = Mappers.getMapper(BmOjSubmitStructMapper.class);

    /**
     * entity转dto
     */
    BmOjSubmitDTO entity2Dto(BmOjSubmit bmOjSubmit);

    /**
     * dto转entity
     */
    BmOjSubmit dto2Entity(BmOjSubmitDTO bmOjSubmitDTO);
}
