package com.mini.pojo.model.vo.operate;

import com.mini.common.enums.str.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/8/13 16:29
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOrderBillVo {

    @Schema(title = "系统交易号")
    private String id;

    @Schema(title = "微信订单号")
    private String payNo;

    @Schema(title = "交易时间")
    private LocalDateTime orderCreateTime;

    @Schema(title = "订单总金额")
    private Integer orderPrice;

    @Schema(title = "实际支付金额")
    private Integer orderActualPrice;

    @Schema(title = "订单商品")
    private String orderProductName;

    @Schema(title = "订单状态")
    private OrderStatus orderStatus;

    @Schema(name = "订单人手机号")
    private String orderPhone;

}
