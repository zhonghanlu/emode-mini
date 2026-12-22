package com.mini.pojo.entity.org;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * <p>
 * 家长表
 * </p>
 *
 * @author zhl
 * @since 2024-11-15
 */
@Schema(description = "家长表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("bm_patriarch")
public class BmPatriarch extends CommonEntity {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId
    private Long id;

    @Schema(title = "家长头像")
    private Long patAvatarId;

    @Schema(title = "家长姓名")
    private String patName;

    @Schema(title = "家长手机号")
    private String patPhone;

    @Schema(title = "家长微信")
    private String patWx;

    @Schema(title = "家长地址")
    private String patAddress;

    @Schema(title = "邀请码")
    private String invitationCode;

    @Schema(title = "家长拉新金额")
    private Integer pullAmount;

    @Schema(title = "是否订阅消息")
    private YesOrNo subscribeMessage;

}
