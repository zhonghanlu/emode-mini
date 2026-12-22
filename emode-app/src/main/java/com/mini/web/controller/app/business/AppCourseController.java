package com.mini.web.controller.app.business;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.app.business.AppCourseBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.annotation.RepeatSubmit;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.query.sale.BmProductAppQuery;
import com.mini.pojo.model.request.wx.BmWxPayQueryRequest;
import com.mini.pojo.model.request.wx.BmWxPayQueryResponse;
import com.mini.pojo.model.request.wx.BmWxPrePayRequest;
import com.mini.pojo.model.request.wx.BmWxPrePayResponse;
import com.mini.pojo.model.vo.business.BmWxOrderDetailVo;
import com.mini.pojo.model.vo.operate.BmPosterVo;
import com.mini.pojo.model.vo.sale.BmProductAppDetailVo;
import com.mini.pojo.model.vo.sale.BmProductAppVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author zhl
 * @create 2025/3/18 16:05
 */
@Tag(description = "课程", name = "课程")
@Slf4j
@Validated
@RestController
@RequestMapping("/app/course")
@RequiredArgsConstructor
public class AppCourseController {

    private final AppCourseBiz appCourseBiz;

    @Operation(summary = "课程海报")
    @GetMapping("/poster")
    public Restful<List<BmPosterVo>> coursePoster() {
        return Restful.OBJECT(appCourseBiz.coursePoster()).build();
    }

    @Operation(summary = "课程查询")
    @GetMapping("/page")
    public Restful<IPage<BmProductAppVo>> courseInfo(@ParameterObject BmProductAppQuery query) {
        return Restful.OBJECT(appCourseBiz.courseInfo(query)).build();
    }

    @Operation(summary = "课程详情查询")
    @GetMapping("/detail/{productId}")
    public Restful<BmProductAppDetailVo> productAppDetailVo(@PathVariable("productId") Long productId) {
        return Restful.OBJECT(appCourseBiz.productAppDetailVo(productId)).build();
    }

    @OptLog
    @Operation(summary = "课程下单详情")
    @GetMapping("/wx-order-detail/{productId}")
    public Restful<BmWxOrderDetailVo> wxOrderDetail(@PathVariable("productId") Long productId) {
        return Restful.OBJECT(appCourseBiz.wxOrderDetail(productId)).build();
    }

    @OptLog
    @Operation(summary = "课程预支付")
    @RepeatSubmit(interval = 1000, message = "已提交订单，请等待")
    @PostMapping("/wx-pre-pay")
    public Restful<BmWxPrePayResponse> wxPrePay(@RequestBody BmWxPrePayRequest request) {
        return Restful.OBJECT(appCourseBiz.wxPrePay(request)).build();
    }

    @OptLog
    @SneakyThrows
    @Operation(summary = "课程支付回调", hidden = true)
    @PostMapping("/wx-pay-notify")
    public String wxPayNotify(@RequestHeader("Wechatpay-Serial") String serial,
                              @RequestHeader("Wechatpay-Signature") String signature,
                              @RequestHeader("Wechatpay-Timestamp") String timestamp,
                              @RequestHeader("Wechatpay-Nonce") String nonce,
                              HttpServletRequest request,
                              HttpServletResponse response) {
        return appCourseBiz.wxPayNotify(serial, signature, timestamp, nonce, request, response);
    }

    @OptLog
    @Operation(summary = "课程支付查询")
    @GetMapping("/wx-pay-query")
    public Restful<BmWxPayQueryResponse> wxPayQuery(@ParameterObject BmWxPayQueryRequest request) {
        return Restful.OBJECT(appCourseBiz.wxPayQuery(request)).build();
    }
}
