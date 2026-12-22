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
public class BmWxCode2PhoneNumberVo {

    @Schema(title = "错误码")
    private int errcode;

    @Schema(title = "错误信息")
    private String errmsg;

    @Schema(title = "手机号信息")
    private PhoneInfo phone_info;


    @Data
    @EqualsAndHashCode(callSuper = false)
    public static class PhoneInfo {
        @Schema(title = "手机号")
        private String phoneNumber;

        @Schema(title = "没有区号的手机号")
        private String purePhoneNumber;

        @Schema(title = "区号")
        private String countryCode;

        @Schema(title = "水印信息")
        private Object watermark;
    }

}
