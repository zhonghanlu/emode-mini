package com.mini.pojo.model.request.pc;

import com.mini.common.enums.str.TestPaperType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhl
 * @create 2025/4/23 13:59
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjTestPaperRequest {

    @NotBlank(message = "试卷名称不能为空")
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

    @NotNull(message = "试卷评判类型不能为空")
    @Schema(title = "系统评定、他评")
    private TestPaperType tpType;

    @NotNull(message = "试卷内容不能为空")
    @Schema(title = "问题列表")
    private List<Long> problemIdList;

    @Schema(title = "试卷标签id列表")
    private List<Long> labelIdList;
}
