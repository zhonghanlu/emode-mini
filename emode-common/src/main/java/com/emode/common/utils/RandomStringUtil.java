package com.emode.common.utils;

import java.util.Random;

/**
 * @author zhl
 * @create 2025/6/20 14:24
 */
public class RandomStringUtil {

    private RandomStringUtil() {
    }

    private static final Random random = new Random();

    /**
     * 生成随机字符串
     *
     * @param length         字符串长度
     * @param useLetters     是否包含字母
     * @param useDigits      是否包含数字
     * @param useLettersCase 是否包含大小写字母
     * @return 随机字符串
     */
    public static String randomString(int length, boolean useLetters, boolean useDigits, boolean useLettersCase) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int type = random.nextInt(3); // 0=大写字母，1=小写字母，2=数字
            if ((useLetters && !useDigits) && type == 2) continue; // 如果只用字母且不用数字，跳过数字类型
            if ((!useLetters || !useLettersCase) && type == 0) type = 1; // 如果不用大小写字母，则全小写或全大写由useLettersCase决定
            if (type == 0) { // 大写字母
                sb.append((char) (random.nextInt(26) + 'A'));
            } else if (type == 1) { // 小写字母
                sb.append((char) (random.nextInt(26) + 'a'));
            } else { // 数字
                sb.append((char) (random.nextInt(10) + '0'));
            }
        }
        return sb.toString();
    }

}
