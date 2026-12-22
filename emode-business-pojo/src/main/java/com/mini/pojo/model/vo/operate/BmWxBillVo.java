package com.mini.pojo.model.vo.operate;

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
public class BmWxBillVo {

    @Schema(title = "交易时间")
    private LocalDateTime tradeTime;

    @Schema(title = "微信订单号")
    private String transactionId;

    @Schema(title = "商户订单号")
    private String outTradeNo;

    @Schema(title = "交易状态")
    private String tradeState;

    @Schema(title = "商品名称")
    private String productName;

    @Schema(title = "订单金额")
    private String totalAmount;

    @Schema(title = "退款金额")
    private String refundAmount;
}
