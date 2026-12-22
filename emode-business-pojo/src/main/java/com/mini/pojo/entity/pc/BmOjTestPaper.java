package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.enums.str.TestPaperType;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 试卷表
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Schema(description = "试卷表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("bm_oj_test_paper")
public class BmOjTestPaper extends CommonEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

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

    @Schema(title = "试卷名称")
    private String testPaperName;

    @Schema(title = "系统评定、他评")
    private TestPaperType tpType;

}
