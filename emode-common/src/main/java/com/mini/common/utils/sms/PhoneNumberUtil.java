package com.mini.common.utils.sms;

import java.util.regex.Pattern;

/**
 * 手机号工具类
 * 该类提供了一个方法来校验手机号是否合法，支持中国大陆的手机号格式，包括移动、联通、电信和广电的号段。
 * 注意：此正则表达式仅供参考，实际应用中可能需要根据最新的运营商政策进行调整。
 */
public final class PhoneNumberUtil {

    private PhoneNumberUtil() {
    }

    // 更新后的手机号正则表达式，支持中国广电的 192 号段
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$|^192\\d{8}$";

    /**
     * 校验手机号是否合法
     *
     * @param phoneNumber 手机号
     * @return true：合法，false：不合法
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            return false;
        }
        // 匹配手机号
        return Pattern.matches(PHONE_REGEX, phoneNumber);
    }
}
