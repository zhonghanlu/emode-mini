package com.mini.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.sale.BmOrderItem;
import com.mini.pojo.model.dto.sale.BmOrderItemDTO;
import com.mini.pojo.model.dto.sale.BmProductDTO;

import java.util.List;

/**
 * <p>
 * 订单详细商品表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-14
 */
public interface BmOrderItemService extends IService<BmOrderItem> {

    /**
     * 批量保存订单商品信息
     */
    void saveBatch(List<BmOrderItemDTO> bmOrderItemDTOList);

    /**
     * 根据订单id查询订单商品信息
     */
    List<BmProductDTO> getProductList(Long orderId);

    /**
     * 订单id查询商品信息
     */
    BmProductDTO getProductDTO(Long orderId);
}
