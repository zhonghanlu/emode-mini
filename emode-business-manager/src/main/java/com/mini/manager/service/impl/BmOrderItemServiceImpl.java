package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.enums.number.Delete;
import com.mini.manager.mapper.BmOrderItemMapper;
import com.mini.manager.service.BmOrderItemService;
import com.mini.pojo.entity.sale.BmOrderItem;
import com.mini.pojo.mapper.sale.BmOrderItemStructMapper;
import com.mini.pojo.model.dto.sale.BmOrderItemDTO;
import com.mini.pojo.model.dto.sale.BmProductDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 订单详细商品表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-14
 */
@Service
@RequiredArgsConstructor
public class BmOrderItemServiceImpl extends ServiceImpl<BmOrderItemMapper, BmOrderItem> implements BmOrderItemService {

    private final BmOrderItemMapper bmOrderItemMapper;

    @Override
    public void saveBatch(List<BmOrderItemDTO> bmOrderItemDTOList) {
        List<BmOrderItem> bmOrderItemList = BmOrderItemStructMapper.INSTANCE.dtoList2EntityList(bmOrderItemDTOList);
        bmOrderItemList.forEach(bmOrderItem -> bmOrderItem.setDelFlag(Delete.NO));
        saveBatch(bmOrderItemList);
    }

    @Override
    public List<BmProductDTO> getProductList(Long orderId) {
        return bmOrderItemMapper.getProductList(orderId);
    }

    @Override
    public BmProductDTO getProductDTO(Long orderId) {
        List<BmProductDTO> productList = bmOrderItemMapper.getProductList(orderId);
        return !productList.isEmpty() ? productList.get(0) : null;
    }
}
