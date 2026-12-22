package com.emode.gen.mapperstruct;

import com.emode.gen.model.dto.GenCodeDTO;
import com.emode.gen.model.dto.GenColumnDTO;
import com.emode.gen.model.dto.GenConfigDTO;
import com.emode.gen.model.dto.GenTableDTO;
import com.emode.gen.model.request.GenConfigRequest;
import com.emode.gen.model.vo.GenColumnVo;
import com.emode.gen.model.vo.GenPreviewVo;
import com.emode.gen.model.vo.GenTableVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 代码生成对象转换
 */
@Mapper
public interface GenTableStructMapper {

    GenTableStructMapper INSTANCE = Mappers.getMapper(GenTableStructMapper.class);

    GenTableVo tableDto2Vo(GenTableDTO dto);

    List<GenTableVo> tableDtoList2VoList(List<GenTableDTO> list);

    GenColumnVo columnDto2Vo(GenColumnDTO dto);

    List<GenColumnVo> columnDtoList2VoList(List<GenColumnDTO> list);

    GenPreviewVo codeDto2Vo(GenCodeDTO dto);

    List<GenPreviewVo> codeDtoList2VoList(List<GenCodeDTO> list);

    GenConfigDTO request2Dto(GenConfigRequest request);
}
