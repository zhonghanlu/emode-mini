package com.mini.pojo.model.request.business;

import com.mini.common.enums.str.IntentionCurTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author zhl
 * @create 2025/4/14 15:43
 * @description 线上核销请求
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOrderVerifyRequest {

    @NotNull(message = "订单id不能为空")
    @Schema(title = "订单id")
    private Long orderId;

    @NotNull(message = "学生id不能为空")
    @Schema(title = "学生id")
    private Long studentId;

    @NotNull(message = "意向上课时间不可为空")
    @Schema(title = "意向上课时间")
    private IntentionCurTime intentionCurTime;

}
