package com.mini.pojo.model.vo.wx;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Author : zhl
 * @Date: 2025/6/9 19:15
 * @Description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmWxSchemeVo {

    @Schema(title = "错误码")
    private int errcode;

    @Schema(title = "错误信息")
    private String errmsg;

    @Schema(title = "手机号信息")
    private String openlink;

    @Schema(title = "实际复制信息")
    private String schemeUrl;
}
