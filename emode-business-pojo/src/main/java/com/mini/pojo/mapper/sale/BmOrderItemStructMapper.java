package com.mini.pojo.mapper.sale;

import com.mini.pojo.entity.sale.BmOrderItem;
import com.mini.pojo.model.dto.sale.BmOrderItemDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/14 14:48
 */
@Mapper
public interface BmOrderItemStructMapper {

    BmOrderItemStructMapper INSTANCE = Mappers.getMapper(BmOrderItemStructMapper.class);


    /**
     * dtoList2EntityList
     */
    List<BmOrderItem> dtoList2EntityList(List<BmOrderItemDTO> bmOrderItemDTOList);
}
