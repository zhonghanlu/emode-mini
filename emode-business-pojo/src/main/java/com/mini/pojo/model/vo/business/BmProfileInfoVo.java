package com.mini.pojo.model.vo.business;

import com.mini.common.enums.str.YesOrNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Author : zhl
 * @Date: 2025/6/9 19:49
 * @Description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmProfileInfoVo {

    @Schema(title = "家长 id")
    private Long patriarchId;

    @Schema(title = "用户头像id")
    private Long avatarId;

    @Schema(title = "用户头像url")
    private String avatarUrl;

    @Schema(title = "用户昵称")
    private String wxName;

    @Schema(title = "用户手机号")
    private String phoneNumber;

    @Schema(title = "用户openId")
    private String openId;

    @Schema(title = "用户unionId")
    private String unionId;

    @Schema(title = "用户邀请码")
    private String invitationCode;

    @Schema(title = "用户拉新金额")
    private Integer pullAmount;

    @Schema(title = "是否订阅消息")
    private YesOrNo subscribeMessage;

}
