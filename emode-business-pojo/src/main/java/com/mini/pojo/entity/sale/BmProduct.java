package com.mini.pojo.entity.sale;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mini.common.enums.str.*;
import com.mini.common.model.CommonEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 课程商品表
 * </p>
 *
 * @author zhl
 * @since 2024-11-25
 */
@Schema(description = "课程商品表")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("bm_product")
public class BmProduct extends CommonEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    @TableId(value = "id")
    private Long id;

    @Schema(title = "课程首页展示图片")
    private String productUrl;

    @Schema(title = "课程首页展示图片id")
    private Long productUrlId;

    @Schema(title = "课程名称")
    private String productName;

    @Schema(title = "课程课时")
    private Integer productHour;

    @Schema(title = "商品价格")
    private Integer productPrice;

    @Schema(title = "优惠后价格")
    private Integer productReducedPrice;

    @Schema(title = "推荐年龄")
    private String recommendAge;

    @Schema(title = "课程详细介绍，默认写死")
    private String courseDetail;

    @Schema(title = "课程描述")
    private String description;

    @Schema(title = "商品课程类型 体验 长期")
    private ProductType productType;

    @Schema(title = "课程语言类型")
    private CourseType courseType;

    @Schema(title = "授课类型，线上、线下....")
    private ClassType classType;

    @Schema(title = "课程状态")
    private ProductStatus status;

    @Schema(title = "课程授课区间（周末、暑假）")
    private String classTime;

    @Schema(title = "上下架状态")
    private ProductShowStatus showStatus;
}
