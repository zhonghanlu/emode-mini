package com.mini.pojo.model.vo.operate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/8/12 15:37
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmBillVo {

    @Schema(title = "订单账单")
    private List<BmOrderBillVo> bmOrderBillVoList;

    @Schema(title = "微信账单")
    private List<BmWxBillVo> bmWxBillVoList;

}
