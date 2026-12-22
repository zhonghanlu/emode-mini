package com.mini.pojo.mapper.org;

import com.mini.pojo.entity.org.BmStuConsumeClassHour;
import com.mini.pojo.model.dto.org.BmStuConsumeClassHourDTO;
import com.mini.pojo.model.vo.org.BmStuConsumeClassHourVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zhl
 * @create 2025/5/14 15:52
 */
@Mapper
public interface BmStuConsumeClassHourStructMapper {

    BmStuConsumeClassHourStructMapper INSTANCE = Mappers.getMapper(BmStuConsumeClassHourStructMapper.class);

    /**
     * dto转vo
     */
    BmStuConsumeClassHourVo dto2Vo(BmStuConsumeClassHourDTO dto);

    /**
     * dtoList转entityList
     */
    List<BmStuConsumeClassHour> dtoList2EntityList(List<BmStuConsumeClassHourDTO> dtoList);
}
