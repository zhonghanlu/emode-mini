package com.mini.pojo.model.vo.operate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

/**
 * @author zhl
 * @create 2025/7/30 15:31
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class BmHomeCourseWorkVo {

    @Schema(title = "最近课程列表-默认展示十条")
    private List<BmCourseHomeVo> courseVoList;

    @Schema(title = "作业列表-默认展示十条")
    private List<BmOjHomeworkHomeVo> ojHomeworkVoList;
}
