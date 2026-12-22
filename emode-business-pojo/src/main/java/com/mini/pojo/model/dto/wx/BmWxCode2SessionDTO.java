package com.mini.pojo.model.dto.wx;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhonghanlu
 * @date 2025年2月26日15:57:43
 * code2Session 结果返回集
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmWxCode2SessionDTO {

    @Schema(title = "unionid")
    private String unionid;

    @Schema(title = "errmsg")
    private String errmsg;

    @Schema(title = "openid")
    private String openid;

    @Schema(title = "errcode")
    private String errcode;

    @JsonProperty("session_key")
    @Schema(title = "sessionKey")
    private String sessionKey;

}
