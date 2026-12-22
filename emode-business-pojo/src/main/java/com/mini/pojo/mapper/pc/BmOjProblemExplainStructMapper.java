package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjProblemExplain;
import com.mini.pojo.model.dto.pc.BmOjProblemExplainDTO;
import com.mini.pojo.model.request.pc.BmOjProblemExplainRequest;
import com.mini.pojo.model.vo.pc.BmOjProblemExplainVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zhl
 * @create 2025/6/18 9:02
 */
@Mapper
public interface BmOjProblemExplainStructMapper {

    BmOjProblemExplainStructMapper INSTANCE = Mappers.getMapper(BmOjProblemExplainStructMapper.class);

    /**
     * request转dto
     */
    BmOjProblemExplainDTO req2Dto(BmOjProblemExplainRequest request);

    /**
     * dto转entity
     */
    BmOjProblemExplain dto2Entity(BmOjProblemExplainDTO dto);

    /**
     * entity转dto
     */
    BmOjProblemExplainDTO entity2Dto(BmOjProblemExplain entity);

    /**
     * dtoList转voList
     */
    List<BmOjProblemExplainVo> dtoList2VoList(List<BmOjProblemExplainDTO> dtoList);
}
