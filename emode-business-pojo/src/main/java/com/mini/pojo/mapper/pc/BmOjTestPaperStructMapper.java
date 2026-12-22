package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjTestPaper;
import com.mini.pojo.model.dto.pc.BmOjTestPaperDTO;
import com.mini.pojo.model.dto.pc.BmOjTestPaperProblemDTO;
import com.mini.pojo.model.request.pc.BmOjTestPaperRequest;
import com.mini.pojo.model.vo.pc.BmOjTestPaperDetailVo;
import com.mini.pojo.model.vo.pc.BmOjTestPaperVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zhl
 * @create 2025/4/23 14:21
 */
@Mapper
public interface BmOjTestPaperStructMapper {

    BmOjTestPaperStructMapper INSTANCE = Mappers.getMapper(BmOjTestPaperStructMapper.class);

    /**
     * req2Entity
     */
    BmOjTestPaper req2Entity(BmOjTestPaperRequest request);

    /**
     * req2Dto
     */
    BmOjTestPaperDTO req2Dto(BmOjTestPaperRequest request);

    /**
     * dto2Entity
     */
    BmOjTestPaper dto2Entity(BmOjTestPaperDTO dto);

    /**
     * dto2vo
     */
    BmOjTestPaperVo dto2vo(BmOjTestPaperDTO dto);

    /**
     * ppd2pdv
     */
    BmOjTestPaperDetailVo ppd2pdv(BmOjTestPaperProblemDTO bmOjTestPaperProblemDTO);

    /**
     * entity2Dto
     */
    BmOjTestPaperDTO entity2Dto(BmOjTestPaper bmOjTestPaper);
}
