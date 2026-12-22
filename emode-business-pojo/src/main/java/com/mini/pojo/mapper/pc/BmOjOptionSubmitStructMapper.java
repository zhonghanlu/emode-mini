package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjOptionSubmit;
import com.mini.pojo.model.dto.pc.BmOjOptionSubmitDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zhl
 * @create 2025/5/9 15:25
 */
@Mapper
public interface BmOjOptionSubmitStructMapper {

    BmOjOptionSubmitStructMapper INSTANCE = Mappers.getMapper(BmOjOptionSubmitStructMapper.class);

    /**
     * dto转entity
     */
    BmOjOptionSubmit dto2Entity(BmOjOptionSubmitDTO dto);

    /**
     * entity转dto
     */
    BmOjOptionSubmitDTO entity2Dto(BmOjOptionSubmit entity);
}
