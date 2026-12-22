package com.mini.pojo.model.request.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhl
 * @create 2025/5/9 14:48
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOJSubmitOptionRequest {

    /**
     * 问题id
     */
    @NotNull(message = "问题id不可为空")
    @Schema(title = "问题id")
    private Long problemId;

    /**
     * 用户输入内容
     */
    @NotNull(message = "用户输入内容不可为空")
    @Schema(title = "用户输入内容")
    private List<Long> input;

}
