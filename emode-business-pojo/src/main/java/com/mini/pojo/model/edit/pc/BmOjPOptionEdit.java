package com.mini.pojo.model.edit.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * <p>
 * 单选、多选、判断选项表
 *
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjPOptionEdit {

    @NotNull(message = "选项主键id不可为空")
    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "问题选项：例如A、B、C；判断为yes,no")
    private String problemOption;

    @Schema(title = "问题选项内容,选择为选择内容，判断值为yes，no")
    private String problemOContent;


}
