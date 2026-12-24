package com.emode.common.constant;

/**
 * @author zhl
 * @create 2024/8/5 10:11
 */
public final class LoginConstant {

    private LoginConstant() {
    }

    // 账户或者密码错误
    public static final String ACCOUNT_PASSWORD_ERROR = "ACCOUNT_PASSWORD_ERROR";

    // 登录失败次数过多被锁定
    public static final String ACCOUNT_LOCKED = "ACCOUNT_LOCKED";

    // 登录成功
    public static final String LOGIN_SUCCESS = "LOGIN_SUCCESS";

    // 小程序登录成功
    public static final String MINI_LOGIN_SUCCESS = "MINI_LOGIN_SUCCESS";

    // 登出成功
    public static final String LOGOUT_SUCCESS = "LOGOUT_SUCCESS";
}
