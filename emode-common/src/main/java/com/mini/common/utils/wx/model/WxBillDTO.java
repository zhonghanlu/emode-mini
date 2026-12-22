package com.mini.common.utils.wx.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/8/12 16:39
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class WxBillDTO {

    /**
     * hash_type
     * 【哈希类型】 哈希类型，固定为SHA1。
     */
    private String hash_type;

    /**
     * hash_value
     * 【哈希值】 账单文件的SHA1摘要值，用于商户侧校验文件的一致性。
     */
    private String hash_value;

    /**
     * download_url
     * 【下载地址】 供下一步请求账单文件的下载地址，该地址5min内有效
     */
    private String download_url;
}
