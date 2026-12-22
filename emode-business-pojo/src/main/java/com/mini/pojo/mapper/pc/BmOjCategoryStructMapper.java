package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjCategory;
import com.mini.pojo.model.dto.pc.BmOjCategoryDTO;
import com.mini.pojo.model.request.pc.BmOjCategoryRequest;
import com.mini.pojo.model.vo.pc.BmOjCategoryVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/21 14:58
 */
@Mapper
public interface BmOjCategoryStructMapper {

    BmOjCategoryStructMapper INSTANCE = Mappers.getMapper(BmOjCategoryStructMapper.class);

    /**
     * req2DTO
     */
    BmOjCategoryDTO req2Dto(BmOjCategoryRequest request);

    /**
     * dto2Entity
     */
    BmOjCategory dto2Entity(BmOjCategoryDTO dto);

    /**
     * dto2Vo
     */
    BmOjCategoryVo dto2Vo(BmOjCategoryDTO dto);

    /**
     * entityList2DtoList
     */
    List<BmOjCategoryDTO> entityList2DtoList(List<BmOjCategory> entityList);

    /**
     * entity2Vo
     */
    BmOjCategoryVo entity2Vo(BmOjCategory bmOjCategory);

    /**
     * dtoList2VoList
     */
    List<BmOjCategoryVo> dtoList2VoList(List<BmOjCategoryDTO> dtoList);
}
