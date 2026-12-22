package com.mini.web.controller.app.business;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.app.business.AppHomeSchoolBiz;
import com.mini.biz.app.business.AppProfileBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.enums.str.MiniAppVersion;
import com.mini.common.utils.webmvc.PageQuery;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.edit.business.BmProfileEdit;
import com.mini.pojo.model.edit.org.BmStudentEdit;
import com.mini.pojo.model.query.business.BmMyApplyQuery;
import com.mini.pojo.model.query.business.BmOrderProfileQuery;
import com.mini.pojo.model.query.org.BmStuConsumeClassHourQuery;
import com.mini.pojo.model.request.business.BmOrderVerifyRequest;
import com.mini.pojo.model.request.wx.BmWxPrePayResponse;
import com.mini.pojo.model.vo.business.*;
import com.mini.pojo.model.vo.edu.BmTutorApplyVo;
import com.mini.pojo.model.vo.org.BmStuConsumeClassHourVo;
import com.mini.pojo.model.vo.wx.BmWxSchemeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @author zhl
 * @create 2025/3/18 16:13
 */
@Tag(description = "个人中心", name = "个人中心")
@Slf4j
@Validated
@RestController
@RequestMapping("/app/profile")
@RequiredArgsConstructor
public class AppProfileController {

    private final AppProfileBiz appProfileBiz;

    private final AppHomeSchoolBiz appHomeSchoolBiz;

    @Operation(summary = "个人信息")
    @GetMapping("/self-info")
    public Restful<BmProfileInfoVo> selfInfo() {
        return Restful.OBJECT(appProfileBiz.selfInfo()).build();
    }

    @OptLog
    @Operation(summary = "订阅消息授权")
    @PostMapping("/subscribe-message")
    public Restful<Void> subscribeMessage() {
        appProfileBiz.subscribeMessage();
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "修改个人信息")
    @PostMapping("/update-self-info")
    public Restful<Void> selfInfo(@RequestBody @Valid BmProfileEdit edit) {
        appProfileBiz.updateSelfInfo(edit);
        return Restful.SUCCESS().build();
    }

    @Operation(summary = "我的孩子信息")
    @GetMapping("/get-stu-info")
    public Restful<List<BmPatriarchStuProfileInfo>> myStuInfo() {
        return Restful.OBJECT(appProfileBiz.getMyStuInfo()).build();
    }

    @Operation(summary = "孩子的课时消耗历史记录")
    @GetMapping("/stu-class-hour-history")
    public Restful<IPage<BmStuConsumeClassHourVo>> stuClassHourHistory(@ParameterObject BmStuConsumeClassHourQuery query) {
        return Restful.OBJECT(appProfileBiz.stuClassHourHistory(query)).build();
    }

    @OptLog
    @Operation(summary = "修改我的孩子信息")
    @PostMapping("/update-stu-info")
    public Restful<Void> updateMyStuInfo(@RequestBody @Valid BmStudentEdit edit) {
        appProfileBiz.updateMyStuInfo(edit);
        return Restful.SUCCESS().build();
    }

    @Operation(summary = "我的课程信息")
    @GetMapping("/get-course-info")
    public Restful<List<BmCourseProfileVo>> myCourseInfo() {
        return Restful.OBJECT(appProfileBiz.getMyCourseInfo()).build();
    }

    @Operation(summary = "我的订单信息")
    @GetMapping("/get-order-info")
    public Restful<List<BmOrderProfileVo>> getMyOrderInfo(@ParameterObject BmOrderProfileQuery query) {
        return Restful.OBJECT(appProfileBiz.getMyOrderInfo(query)).build();
    }

    @OptLog
    @Operation(summary = "待支付-去支付")
    @GetMapping("/order-to-pay/{orderId}")
    public Restful<BmWxPrePayResponse> orderToPay(@PathVariable("orderId") Long orderId) {
        return Restful.OBJECT(appProfileBiz.orderToPay(orderId)).build();
    }

    @OptLog
    @Operation(summary = "线上核销")
    @PostMapping("/verify-order")
    public Restful<Void> verifyOrder(@RequestBody @Valid BmOrderVerifyRequest request) {
        appProfileBiz.verifyOrder(request);
        return Restful.SUCCESS().build();
    }

    @Operation(summary = "核销详情")
    @GetMapping("/verify-detail/{orderId}")
    public Restful<BmOrderVerifyDetailVo> verifyDetail(@PathVariable("orderId") Long orderId) {
        return Restful.OBJECT(appProfileBiz.verifyDetail(orderId)).build();
    }

    @Operation(summary = "我的拉新链接")
    @GetMapping("/pull-new-scheme")
    public Restful<BmWxSchemeVo> pullNewScheme(@ParameterObject MiniAppVersion miniAppVersion) {
        return Restful.OBJECT(appProfileBiz.pullNewScheme(miniAppVersion)).build();
    }

    @Operation(summary = "我的拉新")
    @GetMapping("/pull-new-page")
    public Restful<BmPullNewSelfVo> pullNewPage(@ParameterObject PageQuery query) {
        return Restful.OBJECT(appProfileBiz.pullNewPage(query)).build();
    }

    @Operation(summary = "我的预约")
    @GetMapping("/apply-page")
    public Restful<IPage<BmTutorApplyVo>> applyPage(@ParameterObject BmMyApplyQuery query) {
        return Restful.OBJECT(appHomeSchoolBiz.getMyApplyPage(query)).build();
    }

}
