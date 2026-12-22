package com.emode.example.demo.mapperstruct;

import com.emode.example.demo.entity.DemoItem;
import com.emode.example.demo.model.dto.DemoItemDTO;
import com.emode.example.demo.model.edit.DemoItemEdit;
import com.emode.example.demo.model.request.DemoItemRequest;
import com.emode.example.demo.model.vo.DemoItemVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 对象转换
 */
@Mapper
public interface DemoItemStructMapper {

    DemoItemStructMapper INSTANCE = Mappers.getMapper(DemoItemStructMapper.class);

    DemoItem dto2Entity(DemoItemDTO dto);

    DemoItemDTO entity2Dto(DemoItem entity);

    DemoItemDTO request2Dto(DemoItemRequest request);

    DemoItemDTO edit2Dto(DemoItemEdit edit);

    DemoItemVo dto2Vo(DemoItemDTO dto);
}
