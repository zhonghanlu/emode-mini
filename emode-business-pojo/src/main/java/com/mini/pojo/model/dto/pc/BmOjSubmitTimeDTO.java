package com.mini.pojo.model.dto.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/5/16 15:50
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitTimeDTO {

    @Schema(title = "提交时间")
    private LocalDateTime submitTime;

    @Schema(title = "提交状态")
    private String status;

}
