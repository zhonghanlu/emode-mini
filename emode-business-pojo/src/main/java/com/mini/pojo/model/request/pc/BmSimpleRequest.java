package com.mini.pojo.model.request.pc;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/5/12 16:16
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmSimpleRequest {

    /**
     * 问题id
     */
    private Long problemId;

    /**
     * 用户输入内容
     */
    private List<Long> input;

}
