package com.emode.common.constant;

/**
 * @author zhl
 * @create 2024/7/17 11:01
 */
public final class RedisConstant {

    private RedisConstant() {
    }

    public static final String PLACEHOLDER = ":";

    /**
     * 验证码相关
     */
    public static final String CAPTCHA_CODE_KEY = "captcha:code:";

    /**
     * 登录失败计数 key
     */
    public static final String LOGIN_FAIL_KEY = "login:fail:";

    /**
     * 登录账号锁定 key
     */
    public static final String LOGIN_LOCK_KEY = "login:lock:";

    /**
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = "rate_limit:";

    /**
     * 防重复提交 redis key
     */
    public static final String REPEAT_SUBMIT_KEY = "repeat_submit:";

    /**
     * 系统参数redis key
     */
    public static final String SYS_CONFIG_KEY = "sys_config:";

    /**
     * 默认初始密码参数 key
     */
    public static final String SYS_CONFIG_INIT_PASSWORD = "init_password";

    /**
     * sm解密参数redis key
     */
    public static final String SM2_CACHE_KEY_PREFIX = "sm2-decrypt-cache:";

    /**
     * 微信Access_token key（微信插件使用）
     */
    public static final String WX_ACCESS_TOKEN = "wx_acc_token:";
}
