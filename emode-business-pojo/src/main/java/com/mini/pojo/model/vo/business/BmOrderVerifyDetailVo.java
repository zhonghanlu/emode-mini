package com.mini.pojo.model.vo.business;

import com.mini.common.enums.str.Gender;
import com.mini.common.enums.str.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @Author : zhl
 * @Date: 2025/6/9 21:23
 * @Description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOrderVerifyDetailVo {

    @Schema(title = "核销状态")
    private OrderStatus verifyStatus;

    @Schema(title = "核销编号")
    private String verifyCode;

    /// ////////订单信息////////////
    @Schema(title = "商品图片")
    private String productUrl;

    @Schema(title = "商品名称")
    private String productName;

    @Schema(title = "订单课程详情")
    private String description;

    @Schema(title = "实付金额：已付")
    private Long orderActualPrice;

    /// ////////学生信息////////////
    @Schema(title = "学生 id")
    private Long stuId;

    @Schema(title = "学生姓名")
    private String stuName;

    @Schema(name = "学生性别")
    private Gender stuSex;

    @Schema(name = "学生生日（出生日期）")
    private LocalDateTime stuBirth;

    @Schema(title = "学生当前学校")
    private String stuCurSchool;

    @Schema(title = "学生当前年级")
    private String stuCurGrade;

    /// ////////店铺信息////////////
    @Schema(title = "店铺名称")
    private String orgName;

    @Schema(title = "营业时间")
    private String businessTime;

    @Schema(title = "店铺地址")
    private String orgAddress;
}
