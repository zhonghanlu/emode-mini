package com.mini.common.utils.wx.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Author : zhl
 * @Date: 2025/6/9 19:27
 * @Description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmWxAccessTokenDTO {

    @Schema(title = "access_token")
    private String access_token;

    @Schema(title = "有效期 s")
    private int expires_in;

}
