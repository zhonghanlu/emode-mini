package com.emode.plugin.wx.constant;

/**
 * @author zhl
 * @create 2025/2/26 15:59
 */
public final class WxConstant {
    private WxConstant() {
    }

    // 微信登录 jsCode2Session
    public static final String WX_JS_CODE_URL = "https://api.weixin.qq.com/sns/jscode2session";

    // 获取access_token
    public static final String WX_ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token";

    // 获取手机号
    public static final String WX_JS_CODE_PHONE_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=";

    // 获取公众号文章
    public static final String GZH_ARTICLE_LIST_URL = "https://api.weixin.qq.com/cgi-bin/freepublish/batchget?access_token=";

    // 获取Scheme地址码
    public static final String WX_SCHEME_URL = "https://api.weixin.qq.com/wxa/generatescheme?access_token=";

    // 发送微信订阅消息
    public static final String WX_SEND_TEMPLATE_MESSAGE_URL = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=";


    /// ////////////////////////////默认参数名与默认参数/////////////////////////////////////

    // 请求参数名 appid
    public static final String PARAMS_APP_ID = "appid";

    // 请求参数名 secret
    public static final String PARAMS_SECRET = "secret";

    // 请求参数名 js_code
    public static final String PARAMS_JS_CODE = "js_code";

    // 请求参数名 code
    public static final String PARAMS_CODE = "code";

    // 请求参数名 grant_type
    public static final String PARAMS_GRANT_TYPE = "grant_type";

    // 请求参数名 grant_type 对应的参数值 authorization_code
    public static final String VALUE_GRANT_TYPE = "authorization_code";

    // 获取 access_token
    public static final String VALUE_GRANT_TOKEN_TYPE = "client_credential";

    // 公众号文章请求参数 offset
    public static final String GZH_PARAMS_OFFSET = "offset";

    // 公众号文章请求参数 count
    public static final String GZH_PARAMS_COUNT = "count";

    // 公众号文章请求参数 no_content
    public static final String GZH_PARAMS_NO_CONTENT = "no_content";

    // 小程序获取Scheme码值请求参数名称 jump_wxa
    public static final String JUMP_WXA = "jump_wxa";

    // 小程序获取Scheme码值请求参数名称 jump_wxa path
    public static final String JUMP_WXA_PATH = "path";

    // 小程序获取Scheme码值请求参数名称 jump_wxa query
    public static final String JUMP_WXA_QUERY = "query";

    // 小程序获取Scheme码值请求参数名称 jump_wxa env_version
    public static final String JUMP_WXA_ENV_VERSION = "env_version";

    // 小程序获取Scheme码值请求参数名称 expire_time
    public static final String EXPIRE_TIME = "expire_time";

    // 小程序获取Scheme码值请求参数名称 expire_time
    public static final Integer EXPIRE_TIME_VALUE = 1;

    // 小程序获取Scheme码值请求参数名称 expire_type
    public static final String EXPIRE_TYPE = "expire_type";

    // 小程序获取Scheme码值请求参数名称 expire_type
    public static final Integer EXPIRE_TYPE_VALUE = 1;

    // 小程序获取Scheme码值请求参数名称 expire_interval
    public static final String EXPIRE_INTERVAL = "expire_interval";

    // 小程序获取Scheme码值请求参数名称 expire_interval
    public static final Integer EXPIRE_INTERVAL_VALUE = 30;

}
