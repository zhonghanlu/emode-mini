package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjLabel;
import com.mini.pojo.model.dto.pc.BmOjLabelDTO;
import com.mini.pojo.model.edit.pc.BmOjLabelEdit;
import com.mini.pojo.model.request.pc.BmOjLabelRequest;
import com.mini.pojo.model.vo.pc.BmOjLabelVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/21 16:19
 */
@Mapper
public interface BmOjLabelStructMapper {

    BmOjLabelStructMapper INSTANCE = Mappers.getMapper(BmOjLabelStructMapper.class);

    /**
     * dto转vo
     */
    BmOjLabelVo dto2Vo(BmOjLabelDTO bmOjLabelDTO);

    /**
     * request转dto
     */
    BmOjLabelDTO req2Dto(BmOjLabelRequest request);

    /**
     * entity转vo
     */
    BmOjLabelVo entity2Vo(BmOjLabel bmOjLabel);

    /**
     * dto转entity
     */
    BmOjLabel dto2Entity(BmOjLabelDTO bmOjLabelDTO);

    /**
     * entity转dto
     */
    BmOjLabelDTO entity2Dto(BmOjLabel bmOjLabel);

    /**
     * edit转entity
     */
    BmOjLabel edit2Entity(BmOjLabelEdit edit);

    /**
     * dtoList转voList
     */
    List<BmOjLabelVo> dtoList2VoList(List<BmOjLabelDTO> dtoList);

    /**
     * entityList转dtoList
     */
    List<BmOjLabelDTO> entityList2DtoList(List<BmOjLabel> entityList);
}
