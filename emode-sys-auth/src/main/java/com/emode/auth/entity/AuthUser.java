package com.emode.auth.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.emode.common.enums.str.Gender;
import com.emode.common.enums.str.UserType;
import com.emode.common.enums.str.YesOrNo;
import com.emode.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author zhl
 */
@Schema(description = "用户表")
@TableName("auth_user")
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class AuthUser extends CommonEntity {
    /**
     * 用户表主键
     */
    @Schema(name = "用户表主键")
    @TableId
    private Long id;
    /**
     * 用户名
     */
    @Schema(name = "用户名")
    private String username;
    /**
     * 密码
     */
    @Schema(name = "密码")
    private String password;
    /**
     * 昵称
     */
    @Schema(name = "昵称")
    private String nickname;
    /**
     * 性别
     */
    @Schema(name = "性别")
    private Gender sex;
    /**
     * 头像id
     */
    @Schema(name = "头像id")
    private Long avatarId;
    /**
     * 手机号
     */
    @Schema(name = "手机号")
    private String phone;
    /**
     * 用户类型
     */
    @Schema(name = "用户类型")
    private UserType userType;
    /**
     * 是否需要修改初始密码
     */
    @Schema(name = "是否需要修改初始密码")
    private YesOrNo passwordChangeRequired;
}
