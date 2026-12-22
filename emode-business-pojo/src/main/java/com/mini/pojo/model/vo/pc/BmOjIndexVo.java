package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2026/1/8 14:22
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class BmOjIndexVo {

    /**
     * 问题数量
     */
    @Schema(title = "问题数量")
    private Long problemCount;

    /**
     * 提交数量
     */
    @Schema(title = "提交数量")
    private Long submitCount;

    /**
     * AC率
     */
    @Schema(title = "AC率")
    private Long acRate;

    /**
     * 用户积分
     */
    @Schema(title = "用户积分")
    private Long userScore;

}
