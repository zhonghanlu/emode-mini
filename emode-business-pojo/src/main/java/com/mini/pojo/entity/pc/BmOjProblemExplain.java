package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 题解表
 * </p>
 *
 * @author zhl
 * @since 2025-06-17
 */
@Schema(description = "题解表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_oj_problem_explain")
public class BmOjProblemExplain extends CommonEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "题解人id")
    private Long explainId;

    @Schema(title = "题解人")
    private String explainUsername;

    @Schema(title = "题解题目id")
    private Long explainProblemId;

    @Schema(title = "题解主体")
    private String explainContent;
}
