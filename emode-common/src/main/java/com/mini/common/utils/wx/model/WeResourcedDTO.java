package com.mini.common.utils.wx.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/5/14 10:28
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class WeResourcedDTO {

    /**
     * 原始资源的类型。
     */
    private String original_type;

    /**
     * 使用的加密算法。
     */
    private String algorithm;

    /**
     * 加密后的密文。
     */
    private String ciphertext;

    /**
     * 附加数据，用于验证完整性。
     */
    private String associated_data;

    /**
     * 随机数，用于加密过程。
     */
    private String nonce;

}
