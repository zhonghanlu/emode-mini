package com.mini.oj.judge.simple;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/29 14:47
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmSimpleInput {

    /**
     * 问题id
     */
    private Long problemId;

    /**
     * 用户输入内容
     */
    private List<Long> input;

}
