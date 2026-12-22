package com.mini.pojo.model.dto.pc;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/11/5 16:23
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmAiMessageDTO {

    /**
     * 消息内容
     */
    private String content;

}
