package com.mini.pojo.model.request.wx;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/3/25 17:02
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmWxPatNotifyRequest {

    @Schema(title = "测试使用")
    private Long orderId;

}
