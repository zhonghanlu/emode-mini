package com.mini.common.utils.wx.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/5/14 10:37
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SceneInfo {

    /**
     * 【商户端设备号】 商户下单时传入的商户端设备号（门店号或收银设备ID）。
     */
    private String device_id;

}
