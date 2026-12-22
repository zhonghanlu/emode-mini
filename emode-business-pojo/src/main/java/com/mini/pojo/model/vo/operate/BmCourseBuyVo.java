package com.mini.pojo.model.vo.operate;

import com.mini.common.enums.str.CourseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/7/30 15:37
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmCourseBuyVo {

    @Schema(title = "课程类型")
    private CourseType courseType;

    @Schema(title = "横坐标")
    private String xData;

    @Schema(title = "购买数量")
    private Integer yData;

}
