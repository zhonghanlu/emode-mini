package com.mini.pojo.mapper.pc;

import com.mini.pojo.entity.pc.BmOjOperation;
import com.mini.pojo.model.dto.pc.BmOjOperationDTO;
import com.mini.pojo.model.edit.pc.BmOjOperationDetailEdit;
import com.mini.pojo.model.request.pc.BmOjOperationRequest;
import com.mini.pojo.model.vo.pc.BmOjOperationVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * @author zhl
 * @create 2025/4/21 13:51
 */
@Mapper
public interface BmOjOperationStructMapper {

    BmOjOperationStructMapper INSTANCE = Mappers.getMapper(BmOjOperationStructMapper.class);

    /**
     * req2entity
     */
    BmOjOperation req2entity(BmOjOperationRequest request);

    /**
     * req2dto
     */
    BmOjOperationDTO req2dto(BmOjOperationRequest request);

    /**
     * dto2entity
     */
    BmOjOperation dto2entity(BmOjOperationDTO dto);

    /**
     * entity2Vo
     */
    @Mapping(source = "id", target = "operationId")
    BmOjOperationVo entity2Vo(BmOjOperation entity);

    /**
     * edit2Dto
     */
    @Mapping(source = "operationId", target = "id")
    BmOjOperationDTO edit2Dto(BmOjOperationDetailEdit edit);
}
