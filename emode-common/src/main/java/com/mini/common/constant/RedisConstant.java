package com.mini.common.constant;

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
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = "rate_limit:";

    /**
     * 防重复提交 redis key
     */
    public static final String REPEAT_SUBMIT_KEY = "repeat_submit:";

    ///////////////////////////////////////参数redisKey//////////////////////////////////////////////
    /**
     * 系统参数redis key
     */
    public static final String SYS_CONFIG_KEY = "sys_config:";

    ///////////////////////////////////////加密redisKey//////////////////////////////////////////////
    /**
     * sm解密参数redis key
     */
    public static final String SM2_CACHE_KEY_PREFIX = "sm2-decrypt-cache:";


    /// /////////////////////////////////////业务-机构管理-学生管理//////////////////////////////////////////////
    public static final String SCHOOL_OR_GRADE = "school_or_grade:";

    /**
     * 学生账户分配尾号
     */
    public static final String STU_OJ_SUFFIX = "stu_oj_suffix:";

    /**
     * 默认初始密码
     */
    public static final String SYS_CONFIG_INIT_PASSWORD = "init_password";

    ////////////////////////////////////////业务-课程管理-待分班管理//////////////////////////////////////////////

    /**
     * 确认分班机构id
     */
    public static final String CONFIRMED_CLASS_ORG_ID = "confirmed_class_org_id";

    ////////////////////////////////////////业务-机构管理-课程类型//////////////////////////////////////////////

    /**
     * 课程比例缓存前缀
     */
    public static final String COURSE_TYPE_RATIO = "course_type_ratio";

    /**
     * 预约课程比例缓存前缀
     */
    public static final String COURSE_TYPE_TUTOR_RATIO = "course_type_tutor_ratio";

    /**
     * 课程名称
     */
    public static final String COURSE_NAME = "course_name:";

    /// /////////////////////////////////////业务-机构管理-家长管理//////////////////////////////////////////////

    public static final String INVITATION_CODE = "invitation_code:";

    ////////////////////////////////////////业务-OJ-AI//////////////////////////////////////////////

    /**
     * 多轮对话缓存MAP前缀
     */
    public static final String AI_CHAT_HISTORY = "ai_chat_history:";

    /**
     * 多轮对话缓存轮数前缀
     */
    public static final String AI_CHAT_ROUND_HISTORY = "ai_chat_round_history:";

    /// /////////////////////////////////////业务-订单//////////////////////////////////////////////

    /**
     * 订单支付锁
     */
    public static final String ORDER_PAY_LOCK = "order_pay_lock:";

    /**
     * 订单预支付锁
     */
    public static final String ORDER_PRE_PAY_LOCK = "order_pre_pay_lock:";

    /**
     * 订单过期key
     */
    public static final String ORDER_EXPIRE_KEY = "order_expire_key:";

    /**
     * 订单退款申请key
     */
    public static final String ORDER_REFUND_APPLY_KEY = "order_refund_apply_key:";

    /**
     * 订单退款查询key 并发锁
     */
    public static final String ORDER_REFUND_KEY = "order_refund_key:";

    /// /////////////////////////////////////微信-access_token//////////////////////////////////////////////

    /**
     * 微信Access_token key
     */
    public static final String WX_ACCESS_TOKEN = "wx_acc_token:";

    /// /////////////////////////////////////微信-限额相关//////////////////////////////////////////////

    public static final String WX_QUOTA_LIMIT = "wx_quota_limit:";

    // 公众号文章获取
    public static final String FREEPUBLISH_BATCHGET = "freepublish_batchget";

    /// /////////////////////////////////////OJ-判题队列//////////////////////////////////////////////

    public static final String OJ_JUDGE_THE_TOPIC = "oj_judge_the_topic:";

    public static final String OJ_JUDGE_PROBLEM_DETAIL = "oj_judge_problem_detail:";

    public static final String OJ_JUDGE_THE_TOPIC_RETRY_COUNT = "oj_judge_the_topic_retry_count:";

    /// /////////////////////////////////////OJ-题目唯一编号//////////////////////////////////////////////

    public static final String BM_PROBLEM_SEQ_NO = "bm_problem_seq_no:";
}
