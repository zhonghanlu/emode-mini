package com.mini.web.controller.manager.operate;

import com.mini.biz.manager.operate.BmReportBiz;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.query.operate.BmClassHourReportQuery;
import com.mini.pojo.model.vo.operate.BmClassHourReportVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhl
 * @create 2025/8/11 15:35
 */
@Tag(name = "报表管理", description = "报表管理")
@Slf4j
@Validated
@RestController
@RequestMapping("/bm-report")
@RequiredArgsConstructor
public class BmReportController {

    private final BmReportBiz bmReportBiz;

    @Operation(summary = "课时报告分页查询")
    @GetMapping("/class-hour-page")
    public Restful<BmClassHourReportVo> page(@ParameterObject BmClassHourReportQuery query) {
        return Restful.OBJECT(bmReportBiz.page(query)).build();
    }

}
