package com.mini.pojo.entity.sale;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 订单详细商品表
 * </p>
 *
 * @author zhl
 * @since 2025-04-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bm_order_item")
@Schema(title = "BmOrderItem对象", description = "订单详细商品表")
public class BmOrderItem extends CommonEntity {

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "订单id")
    private Long orderId;

    @Schema(title = "商品id")
    private Long productId;

    @Schema(title = "商品名称")
    private String productTitle;
}
