package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 试卷标签关系表
 * </p>
 *
 * @author zhl
 * @since 2025-05-19
 */
@Schema(description = "试卷标签关系表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_oj_tp_label")
public class BmOjTpLabel implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "试卷id")
    private Long tpId;

    @Schema(title = "标签id")
    private Long labelId;

    @Schema(title = "标签名称")
    private String labelName;


}
