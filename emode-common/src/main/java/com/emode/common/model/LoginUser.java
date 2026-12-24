package com.emode.common.model;

import com.emode.common.enums.str.UserType;
import com.emode.common.enums.str.YesOrNo;
import lombok.Data;

import java.util.Set;

/**
 * @author zhl
 * @create 2024/7/16 17:23
 */
@Data
public class LoginUser {

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 用户名
     */
    private UserType userType;

    /**
     * 用户手机号
     */
    private String phoneNumber;

    /**
     * 菜单权限
     */
    private Set<String> menuPermission;

    /**
     * 角色权限
     */
    private Set<String> rolePermission;

    /**
     * 是否仍在使用初始密码（仅用于登录后提示修改密码）
     */
    private YesOrNo passwordChangeRequired;

}
