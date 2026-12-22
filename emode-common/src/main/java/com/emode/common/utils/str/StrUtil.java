package com.emode.common.utils.str;

import org.apache.commons.lang3.StringUtils;

/**
 * @author zhl
 * @source_auth ruoyi
 */
public class StrUtil extends StringUtils {

    public static String str(CharSequence cs) {
        return null == cs ? null : cs.toString();
    }

    public static String hide(CharSequence str, int startInclude, int endExclude) {
        return replace(str, startInclude, endExclude, '*');
    }

    public static String getPartAfterLastDelimiter(String str, String delimiter) {
        int index = str.lastIndexOf(delimiter);
        if (index != -1) {
            // 确保分隔符不是字符串的最后一个字符
            if (index < str.length() - delimiter.length()) {
                return str.substring(index + delimiter.length());
            } else {
                // 如果分隔符是最后一个字符，返回空字符串
                return "";
            }
        }
        // 如果没有找到分隔符，返回空字符串
        return "";
    }

    public static String replace(CharSequence str, int startInclude, int endExclude, char replacedChar) {
        if (isEmpty(str)) {
            return str(str);
        } else {
            int strLength = str.length();
            if (startInclude > strLength) {
                return str(str);
            } else {
                if (endExclude > strLength) {
                    endExclude = strLength;
                }

                if (startInclude > endExclude) {
                    return str(str);
                } else {
                    char[] chars = new char[strLength];

                    for (int i = 0; i < strLength; ++i) {
                        if (i >= startInclude && i < endExclude) {
                            chars[i] = replacedChar;
                        } else {
                            chars[i] = str.charAt(i);
                        }
                    }

                    return new String(chars);
                }
            }
        }
    }

    /**
     * 去除末尾空格
     */
    public static String removeLastSpace(String inputStr) {
        if (StringUtils.isNotEmpty(inputStr)) {
            char[] chars = inputStr.toCharArray();
            if (chars[chars.length - 1] == ' ') {
                return new String(chars, 0, chars.length - 1);
            } else {
                return inputStr;
            }
        }
        return inputStr;
    }

    /**
     * 去除末尾换行符
     */
    public static String removeLastNewLine(String input) {
        if (StringUtils.isEmpty(input)) {
            return input;
        }

        while (!input.isEmpty() && (input.charAt(input.length() - 1) == '\n'
                || input.charAt(input.length() - 1) == '\r'
                || input.charAt(input.length() - 1) == ' ')) {
            input = input.substring(0, input.length() - 1);
        }

        return input;
    }

}
