package com.emode.common.constant;

/**
 * @author zhl
 * @create 2024/11/12 15:20
 */
public final class ErrorCodeConstant {

    private ErrorCodeConstant() {
    }

    // 数据库错误
    public static final Integer DB_ERROR = 50001;

    // 业务错误
    public static final Integer BUSINESS_ERROR = 50002;

    // 参数错误
    public static final Integer PARAM_ERROR = 50003;

    // OJ编译错误
    public static final Integer OJ_COMPILE_ERROR = 50004;

    // OJ运行错误
    public static final Integer OJ_RUN_ERROR = 50005;

    // OJ通用错误
    public static final Integer OJ_ERROR = 50006;
}
