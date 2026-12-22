package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjLanguage;
import com.mini.pojo.model.dto.pc.BmOjLanguageDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/29 13:59
 */
@Mapper
public interface BmOjLanguageStructMapper {

    BmOjLanguageStructMapper INSTANCE = Mappers.getMapper(BmOjLanguageStructMapper.class);

    /**
     * entity 转 dto
     */
    BmOjLanguageDTO entity2Dto(BmOjLanguage bmOjLanguage);

    /**
     * entityList2DtoList
     */
    List<BmOjLanguageDTO> entityLise2DtoList(List<BmOjLanguage> entityList);
}
