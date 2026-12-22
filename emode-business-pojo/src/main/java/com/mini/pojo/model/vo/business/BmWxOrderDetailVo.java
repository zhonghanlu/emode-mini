package com.mini.pojo.model.vo.business;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/3/25 17:02
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class BmWxOrderDetailVo {

    @Schema(title = "商品原始价格")
    private Integer sourcePrice;

    @Schema(title = "商品优惠价格")
    private Integer reducedPrice;

    @Schema(title = "用户拉新可减价格")
    private Integer drainagePrice;

    @Schema(title = "商品实际支付价格")
    private Integer actualPrice;
}
