package com.mini.pojo.model.vo.course;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/12/5 17:34
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmCourseStuPicItemVo {

    @Schema(title = "文件id")
    private Long fileId;

    @Schema(title = "文件地址")
    private String fileUrl;

}
