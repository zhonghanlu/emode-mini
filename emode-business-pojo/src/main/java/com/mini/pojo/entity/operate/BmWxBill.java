package com.mini.pojo.entity.operate;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 微信方-交易账单数据-天统计
 * </p>
 *
 * @author zhl
 * @since 2025-08-13
 */
@Schema(description = "微信方-交易账单数据-天统计")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_wx_bill")
public class BmWxBill implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "交易时间")
    private LocalDateTime tradeTime;

    @Schema(title = "appid")
    private String appId;

    @Schema(title = "商户id")
    private String mchId;

    @Schema(title = "微信订单号")
    private String transactionId;

    @Schema(title = "商户订单号")
    private String outTradeNo;

    @Schema(title = "交易状态")
    private String tradeState;

    @Schema(title = "商品名称")
    private String productName;

    @Schema(title = "订单金额")
    private String totalAmount;

    @Schema(title = "退款金额")
    private String refundAmount;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;


}
