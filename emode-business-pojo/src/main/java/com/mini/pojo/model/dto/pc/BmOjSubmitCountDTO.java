package com.mini.pojo.model.dto.pc;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/5/27 10:12
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitCountDTO {

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 正确提交量
     */
    private Long submitCount;
}
