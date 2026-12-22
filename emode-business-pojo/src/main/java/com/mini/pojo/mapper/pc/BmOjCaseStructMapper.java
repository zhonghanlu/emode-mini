package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjCase;
import com.mini.pojo.model.dto.pc.BmOjCaseDTO;
import com.mini.pojo.model.vo.pc.BmOjCaseDetailVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/22 14:29
 */
@Mapper
public interface BmOjCaseStructMapper {

    BmOjCaseStructMapper INSTANCE = Mappers.getMapper(BmOjCaseStructMapper.class);

    @Mapping(source = "id", target = "caseId")
    BmOjCaseDetailVo entityToDetailVo(BmOjCase entity);

    /**
     * entity转vo
     */
    List<BmOjCaseDetailVo> entity2DetailVo(List<BmOjCase> entityList);

    /**
     * entityList转dtoList
     */
    List<BmOjCaseDTO> entityList2DtoList(List<BmOjCase> bmOjCaseList);

    /**
     * entityList转detailList
     */
    @Mapping(source = "id", target = "caseId")
    List<BmOjCaseDetailVo> entityList2DetailList(List<BmOjCase> bmOjCaseList1);
}
