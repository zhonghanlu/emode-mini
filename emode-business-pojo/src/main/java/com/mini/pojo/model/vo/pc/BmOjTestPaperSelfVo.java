package com.mini.pojo.model.vo.pc;

import com.mini.common.enums.str.TestPaperType;
import com.mini.common.enums.str.YesOrNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/4/23 14:00
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjTestPaperSelfVo {

    @Schema(title = "唯一关联主键id：代表用户与此试卷唯一关联关系")
    private Long id;

    @Schema(title = "试卷主键id")
    private Long paperId;

    @Schema(title = "试卷名称")
    private String testPaperName;

    @Schema(title = "图片地址")
    private String picUrl;

    @Schema(title = "所得分数")
    private Integer score;

    @Schema(title = "试卷分数")
    private Integer tpScore;

    @Schema(title = "系统评定、他评")
    private TestPaperType tpType;

    @Schema(title = "是否完成")
    private YesOrNo status;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "题目数量")
    private Integer problemCount;

    @Schema(title = "已完成题目数量")
    private Integer problemCountFinish;
}
