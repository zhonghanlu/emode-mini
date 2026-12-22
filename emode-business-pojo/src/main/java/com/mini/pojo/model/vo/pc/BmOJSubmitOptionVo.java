package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/5/9 14:48
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOJSubmitOptionVo {

    /**
     * 问题id
     */
    @Schema(title = "问题id")
    private Long problemId;

    /**
     * 用户输入内容
     */
    @Schema(title = "用户输入内容")
    private List<Long> input;

    /**
     * 答案
     */
    @Schema(title = "答案")
    private List<Long> answer;

    /**
     * 结果：多选少选漏选，全判定为false
     */
    @Schema(title = "结果：多选少选漏选，全判定为false")
    private Boolean result;

}
