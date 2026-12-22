package com.mini.pojo.model.request.wx;

import com.mini.common.enums.str.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/3/25 17:05
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class BmWxPayQueryResponse {

    @Schema(title = "订单id")
    private Long orderId;

    @Schema(title = "订单状态")
    private OrderStatus orderStatus;

}
