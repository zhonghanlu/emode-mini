package com.mini.pojo.model.dto.pc;

import com.mini.common.enums.str.TestPaperType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/4/23 13:58
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjTestPaperDTO {

    @Schema(title = "主键id")
    private Long id;

    @Schema(title = "试卷名称")
    private String testPaperName;

    @Schema(title = "试卷图片id")
    private Long picId;

    @Schema(title = "试卷图片url")
    private String picUrl;

    @Schema(title = "试卷类型")
    private Long tpCategoryId;

    @Schema(title = "试卷类型名称")
    private String tpCategoryName;

    @Schema(title = "试卷分类祖籍")
    private String tpCategoryAncestors;

    @Schema(title = "试卷分数")
    private Integer tpScore;

    @Schema(title = "系统评定、他评")
    private TestPaperType tpType;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "创建人")
    private String createBy;

    @Schema(title = "题目数量")
    private Integer problemCount;
}
