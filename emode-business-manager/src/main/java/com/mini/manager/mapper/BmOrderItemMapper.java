package com.mini.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mini.pojo.entity.sale.BmOrderItem;
import com.mini.pojo.model.dto.sale.BmProductDTO;

import java.util.List;

/**
 * <p>
 * 订单详细商品表 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2025-04-14
 */
public interface BmOrderItemMapper extends BaseMapper<BmOrderItem> {

    List<BmProductDTO> getProductList(Long orderId);
}
