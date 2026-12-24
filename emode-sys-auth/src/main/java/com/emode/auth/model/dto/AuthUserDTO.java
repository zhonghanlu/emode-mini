package com.emode.auth.model.dto;

import com.emode.common.enums.str.Gender;
import com.emode.common.enums.str.UserType;
import com.emode.common.enums.str.YesOrNo;
import lombok.Data;

/**
 * @author zhl
 */
@Data
public class AuthUserDTO {
    /**
     * 用户表主键
     */
    private Long id;
    /**
     * 用户名
     */
    private String username;
    /**
     * 密码
     */
    private String password;
    /**
     * 昵称
     */
    private String nickname;
    /**
     * 性别
     */
    private Gender sex;
    /**
     * 头像id
     */
    private Long avatarId;

    /**
     * 头像url
     */
    private String avatarUrl;

    /**
     * 手机号
     */
    private String phone;
    /**
     * 用户类型
     */
    private UserType userType;
    /**
     * 是否需要修改初始密码
     */
    private YesOrNo passwordChangeRequired;
}
