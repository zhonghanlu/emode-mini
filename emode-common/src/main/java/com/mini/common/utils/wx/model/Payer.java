package com.mini.common.utils.wx.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @Author : zhl
 * @Date: 2025/4/8 19:54
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class Payer {

    /**
     * 用户的openId
     */
    private String openid;

}
