package com.mini.pojo.model.dto.sale;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/14 14:46
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOrderItemDTO {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "订单id")
    private Long orderId;

    @Schema(title = "商品id")
    private Long productId;

    @Schema(title = "商品名称")
    private String productTitle;

}
