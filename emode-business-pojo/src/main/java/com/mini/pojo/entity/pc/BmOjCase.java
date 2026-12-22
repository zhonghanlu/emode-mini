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
 * 测试用例表
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Schema(description = "测试用例表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("bm_oj_case")
public class BmOjCase implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键 id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "问题 id")
    private Long problemId;

    @Schema(title = "输入")
    private String inputCase;

    @Schema(title = "输出")
    private String outputCase;


}
