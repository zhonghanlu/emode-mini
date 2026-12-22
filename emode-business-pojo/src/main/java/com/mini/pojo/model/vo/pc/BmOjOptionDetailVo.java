package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/22 13:56
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjOptionDetailVo {

    @Schema(title = "选项主键id")
    private Long optionId;

    @Schema(title = "问题选项：例如A、B、C；判断为yes,no")
    private String problemOption;

    @Schema(title = "问题选项内容,选择为选择内容，判断值为yes，no")
    private String problemOContent;

}
