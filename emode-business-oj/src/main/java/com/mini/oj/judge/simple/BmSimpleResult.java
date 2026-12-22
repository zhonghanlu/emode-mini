package com.mini.oj.judge.simple;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/29 14:42
 * @desc 基础题目，返回结果 单选 判断 多选
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class BmSimpleResult {

    @Schema(title = "结果：多选少选漏选，全判定为false")
    private boolean result;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "输入")
    private List<Long> input;

    @Schema(title = "答案 具体内容")
    private List<Long> answerIdList;

    @Schema(title = "答案 具体内容")
    private List<String> answer;

}
