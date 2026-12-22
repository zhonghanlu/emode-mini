package com.mini.pojo.entity.sale;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.enums.str.OrderStatus;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 订单表
 * </p>
 *
 * @author zhl
 * @since 2024-11-25
 */
@Schema(description = "订单表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("bm_order")
public class BmOrder extends CommonEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(name = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(name = "支付号")
    private String payNo;

    @Schema(name = "支付时间")
    private String payTime;

    @Schema(name = "订单创建时间")
    private LocalDateTime orderCreateTime;

    @Schema(name = "订单总金额")
    private Integer orderPrice;

    @Schema(name = "订单优惠价格")
    private Integer orderReducedPrice;

    @Schema(name = "订单实际支付价格")
    private Integer orderActualPrice;

    @Schema(name = "订单商品名称")
    private String orderProductName;

    @Schema(name = "订单核销人")
    private String orderConsume;

    @Schema(name = "核销单号")
    private String consumeNo;

    @Schema(name = "订单状态")
    private OrderStatus orderStatus;

    @Schema(name = "订单人手机号")
    private String orderPhone;

    @Schema(name = "被核销人（此处指学生）")
    private Long orderConsumedId;

    @Schema(name = "学生姓名")
    private String orderConsumedName;

    @Schema(name = "预支付id")
    private String prepayId;
}
