package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjStuPaperTemp;
import com.mini.pojo.model.dto.pc.BmOjStuPaperTempDTO;
import com.mini.pojo.model.edit.pc.BmOjStuPaperTempEdit;
import com.mini.pojo.model.request.pc.BmOjStuPaperTempRequest;
import com.mini.pojo.model.vo.pc.BmOjStuPaperTempVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zhl
 * @create 2025/5/12 15:45
 */
@Mapper
public interface BmOjStuPaperTempStructMapper {

    BmOjStuPaperTempStructMapper INSTANCE = Mappers.getMapper(BmOjStuPaperTempStructMapper.class);

    /**
     * dtoList2EntityList
     */
    List<BmOjStuPaperTemp> dtoList2EntityList(List<BmOjStuPaperTempDTO> dtoList);

    /**
     * editList2DtoList
     */
    List<BmOjStuPaperTempDTO> editList2DtoList(List<BmOjStuPaperTempEdit> editList);

    /**
     * reqList2DtoList
     */
    List<BmOjStuPaperTempDTO> reqList2DtoList(List<BmOjStuPaperTempRequest> reqList);

    /**
     * dto2Vo
     */
    List<BmOjStuPaperTempVo> dtoList2VoList(List<BmOjStuPaperTempDTO> dtoList);

    /**
     * entityList2DtoList
     */
    List<BmOjStuPaperTempDTO> entityList2DtoList(List<BmOjStuPaperTemp> entityList);
}
