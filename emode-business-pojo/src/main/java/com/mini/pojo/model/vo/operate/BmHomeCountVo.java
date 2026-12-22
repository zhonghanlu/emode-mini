package com.mini.pojo.model.vo.operate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/7/30 16:07
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmHomeCountVo {

    @Schema(title = "课时总量")
    private Integer classHour;

    @Schema(title = "课时消耗")
    private Integer classHourConsume;

    @Schema(title = "成交额")
    private Integer dealAmount;

    @Schema(title = "学生数量")
    private Integer studentCount;

    @Schema(title = "作业数量")
    private Integer workCount;
}
