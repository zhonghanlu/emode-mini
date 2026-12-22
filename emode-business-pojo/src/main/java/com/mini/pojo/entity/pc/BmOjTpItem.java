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
 * 试卷从表
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Schema(description = "试卷从表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_oj_tp_item")
public class BmOjTpItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "试卷id")
    private Long tpId;


}
