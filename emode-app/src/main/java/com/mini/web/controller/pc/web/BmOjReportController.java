package com.mini.web.controller.pc.web;

import com.mini.biz.pc.BmOjReportBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.query.pc.BmOjHomeWorkSubmitCountQuery;
import com.mini.pojo.model.query.pc.BmOjSubmitCountQuery;
import com.mini.pojo.model.vo.pc.BmOjHomeWorkSubmitCountVo;
import com.mini.pojo.model.vo.pc.BmOjSubmitCountVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhl
 * @create 2025/5/16 13:59
 */
@Tag(name = "首页矢量图", description = "首页矢量图")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-report")
public class BmOjReportController {

    private final BmOjReportBiz bmOjReportBiz;

    @OptLog
    @Operation(summary = "普通题目提交量")
    @GetMapping("/submit-count")
    public Restful<BmOjSubmitCountVo> submitCount(@ParameterObject BmOjSubmitCountQuery query) {
        return Restful.OBJECT(bmOjReportBiz.submitCount(query)).build();
    }

    @OptLog
    @Operation(summary = "作业提交量")
    @GetMapping("/home-work-submit-count")
    public Restful<BmOjHomeWorkSubmitCountVo> homeWorkSubmitCount(@ParameterObject BmOjHomeWorkSubmitCountQuery query) {
        return Restful.OBJECT(bmOjReportBiz.homeWorkSubmitCount(query)).build();
    }


}
