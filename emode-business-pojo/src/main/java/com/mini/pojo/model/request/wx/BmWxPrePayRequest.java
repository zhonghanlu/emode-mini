package com.mini.pojo.model.request.wx;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/3/25 17:01
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmWxPrePayRequest {

    /**
     * 暂且为单商品
     */
    @Schema(title = "商品id")
    private Long productId;

}
