package com.emode.example.demo.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.emode.common.enums.str.YesOrNo;
import com.emode.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * CRUD 模板示例实体
 */
@Data
@TableName("ex_demo_item")
@Schema(description = "CRUD 模板示例")
@EqualsAndHashCode(callSuper = true)
public class DemoItem extends CommonEntity {

    /**
     * 主键id
     */
    @Schema(title = "主键id")
    @TableId
    private Long id;

    /**
     * 名称
     */
    @Schema(title = "名称")
    private String name;

    /**
     * 编码
     */
    @Schema(title = "编码")
    private String code;

    /**
     * 状态
     */
    @Schema(title = "状态")
    private YesOrNo status;

    /**
     * 排序
     */
    @Schema(title = "排序")
    private Integer sort;

    /**
     * 备注
     */
    @Schema(title = "备注")
    private String remark;
}
