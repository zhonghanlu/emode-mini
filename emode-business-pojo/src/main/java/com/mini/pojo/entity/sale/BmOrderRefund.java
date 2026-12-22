package com.mini.pojo.entity.sale;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 微信退款详细信息
 * </p>
 *
 * @author zhl
 * @since 2025-08-07
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("bm_order_refund")
@Schema(title = "BmOrderRefund对象", description = "微信退款详细信息")
public class BmOrderRefund implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    @Schema(title = "微信方退款id")
    private String refundId;

    @Schema(title = "关联退款订单号id")
    private Long outRefundNo;

    @Schema(title = "微信方唯一id")
    private String transactionId;

    @Schema(title = "下单的订单id")
    private Long outTradeNo;

    @Schema(title = "退款渠道 ORIGINAL:原路退款 BALANCE:退回到余额 OTHER_BALANCE:原账户异常退到其他余额账户 OTHER_BANKCARD: 原银行卡异常退到其他银行卡(发起异常退款成功后返回)")
    private String channel;

    @Schema(title = "退款入账账户")
    private String userReceivedAccount;

    @Schema(title = "退款成功时间")
    private LocalDateTime successTime;

    @Schema(title = "退款创建申请时间")
    private LocalDateTime createTime;

    @Schema(title = "退款状态 SUCCESS:退款成功 CLOSED:退款关闭 PROCESSING:退款处理中")
    private String status;

    @Schema(title = "资金账户 UNSETTLED:未结算资金 AVAILABLE:可用余额 UNAVAILABLE:不可用余额 OPERATION:运营账户 BASIC:基本账户（含可用余额和不可用余额） ECNY_BASIC:数字人民币基本账户")
    private String fundsAccount;

    @Schema(title = "退款总金额")
    private String amountRefund;

    @Schema(title = "备注")
    private String remark;


}
