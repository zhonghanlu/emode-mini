package com.mini.pojo.model.dto.pc;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/5/27 9:59
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjCourseStuPaperDTO {

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 题目总数
     */
    private Long problemNum;

}
