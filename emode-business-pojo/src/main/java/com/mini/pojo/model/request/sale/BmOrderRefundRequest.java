package com.mini.pojo.model.request.sale;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/8/6 16:19
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOrderRefundRequest {

    @NotNull(message = "订单id不能为空")
    @Schema(title = "订单id")
    private Long id;

    @NotBlank(message = "支付号不能为空")
    @Schema(title = "支付号")
    private String payNo;

    @NotNull(message = "退款金额不能为空")
    @Schema(title = "退款金额")
    private Integer refundPrice;

}
