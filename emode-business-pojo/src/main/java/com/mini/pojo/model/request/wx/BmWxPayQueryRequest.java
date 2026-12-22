package com.mini.pojo.model.request.wx;

import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/3/25 17:05
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmWxPayQueryRequest {

    /**
     * 订单ID
     */
    @NotNull(message = "订单id不可为空")
    @Parameter(description = "订单id")
    private Long orderId;

}
