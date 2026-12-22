package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjProblem;
import com.mini.pojo.entity.pc.BmOjProblemExplain;
import com.mini.pojo.model.dto.pc.BmOjProblemDTO;
import com.mini.pojo.model.dto.pc.BmOjProblemExplainDTO;
import com.mini.pojo.model.edit.pc.BmOjProblemEdit;
import com.mini.pojo.model.vo.pc.BmOjProblemVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/21 10:43
 */
@Mapper
public interface BmOjProblemStructMapper {

    BmOjProblemStructMapper INSTANCE = Mappers.getMapper(BmOjProblemStructMapper.class);

    /**
     * entity2dto
     */
    BmOjProblemDTO entity2Dto(BmOjProblem entity);

    /**
     * dto2entity
     */
    BmOjProblem dto2Entity(BmOjProblemDTO dto);

    /**
     * dto2vo
     */
    BmOjProblemVo dto2vo(BmOjProblemDTO bmOjProblemDTO);

    /**
     * edit2dto
     */
    BmOjProblemDTO edit2Dto(BmOjProblemEdit edit);

    /**
     * entityList2DtoList
     */
    List<BmOjProblemExplainDTO> entityList2DtoList(List<BmOjProblemExplain> entityList);
}
