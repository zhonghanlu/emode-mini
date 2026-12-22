package com.mini.pojo.model.dto.operate;

import com.mini.common.enums.str.CourseType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/7/31 16:44
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmCourseBuyDTO {

    /**
     * 课程类型
     */
    private CourseType courseType;

    /**
     * 购买数量
     */
    private Integer buyCount;

    /**
     * 创建时间 购买时间
     */
    private LocalDateTime createTime;

}
