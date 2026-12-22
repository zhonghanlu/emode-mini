package com.mini.pojo.model.dto.pc;

import com.mini.common.enums.str.TestPaperType;
import com.mini.pojo.entity.pc.BmOjLabel;
import com.mini.pojo.entity.pc.BmOjTpLabel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/23 15:28
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjTestPaperProblemDTO {

    @Schema(title = "试卷主键id")
    private Long id;

    @Schema(title = "试卷封面id")
    private Long picId;

    @Schema(title = "试卷封面url")
    private String picUrl;

    @Schema(title = "试卷名称")
    private String testPaperName;

    @Schema(title = "试卷分数")
    private Integer tpScore;

    @Schema(title = "系统评定、他评")
    private TestPaperType tpType;

    @Schema(title = "试卷分类id")
    private Long tpCategoryId;

    @Schema(title = "试卷分类名称")
    private String tpCategoryName;

    @Schema(title = "试卷标签列表")
    private List<BmOjTpLabel> tpLabelList;

    @Schema(title = "试卷详情数据")
    private List<BmOjProblemPaperDTO> bmOjProblemPaperDTOList;

}
