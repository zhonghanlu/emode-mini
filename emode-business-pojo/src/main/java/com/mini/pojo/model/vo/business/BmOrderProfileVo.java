package com.mini.pojo.model.vo.business;

import com.mini.common.enums.str.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/1 15:26
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOrderProfileVo {

    @Schema(title = "订单id")
    private Long id;

    @Schema(title = "商品图片")
    private String productUrl;

    @Schema(title = "商品名称")
    private String productName;

    @Schema(title = "商品描述")
    private String description;

    @Schema(title = "订单状态")
    private OrderStatus orderStatus;

    @Schema(title = "订单价格：应付")
    private Long orderPrice;

    @Schema(title = "实付金额：已付")
    private Long orderActualPrice;

    @Schema(title = "已核销人")
    private String orderConsumedName;
}
