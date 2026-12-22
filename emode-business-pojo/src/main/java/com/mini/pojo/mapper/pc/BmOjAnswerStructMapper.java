package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjAnswer;
import com.mini.pojo.model.dto.pc.BmOjAnswerDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/29 14:54
 */
@Mapper
public interface BmOjAnswerStructMapper {

    BmOjAnswerStructMapper INSTANCE = Mappers.getMapper(BmOjAnswerStructMapper.class);

    /**
     * entityList2DtoList
     */
    List<BmOjAnswerDTO> entityList2DtoList(List<BmOjAnswer> bmOjAnswerList);
}
