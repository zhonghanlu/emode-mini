package com.mini.pojo.model.request.wx;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * @author zhl
 * @create 2025/3/25 17:02
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class BmWxPrePayResponse {

    @Schema(title = "订单id")
    private Long orderId;

    @Schema(title = "预支付id")
    private String prepayId;

    @Schema(title = "商品原始价格")
    private Integer sourcePrice;

    @Schema(title = "商品优惠价格")
    private Integer reducedPrice;

    @Schema(title = "用户拉新可减价格")
    private Integer drainagePrice;

    @Schema(title = "商品实际支付价格")
    private Integer actualPrice;

    @Schema(title = "订单支付超时时间，单位秒")
    private Integer expireTime;

    @Schema(title = "微信支付签名:包含小程序调起支付所有参数，按需取用")
    private Map<String, String> paySignMap;

}
