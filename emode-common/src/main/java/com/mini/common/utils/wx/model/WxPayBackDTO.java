package com.mini.common.utils.wx.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/5/14 10:34
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class WxPayBackDTO {

    private String appid;

    private String mchid;

    private String out_trade_no;

    private String transaction_id;

    private String trade_type;

    private String trade_state;

    private String trade_state_desc;

    private String bank_type;

    private String attach;

    private String success_time;

    private Payer payer;

    private AmountBack amount;

    private SceneInfo scene_info;

    private Object[] promotion_detail;
}
