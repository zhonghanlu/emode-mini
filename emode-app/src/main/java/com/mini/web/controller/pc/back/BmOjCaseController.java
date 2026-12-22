package com.mini.web.controller.pc.back;


import com.mini.biz.pc.BmOjCaseBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.edit.pc.BmOjCaseEdit;
import com.mini.pojo.model.request.pc.BmOjCaseDetailRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * <p>
 * 测试用例表 前端控制器
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Tag(name = "测试用例管理", description = "测试用例管理")
@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-case")
public class BmOjCaseController {

    private final BmOjCaseBiz bmOjCaseBiz;

    @OptLog
    @Operation(summary = "新增测试用例")
    @PostMapping("/add")
    public Restful<Void> add(@RequestBody @Valid BmOjCaseDetailRequest request) {
        bmOjCaseBiz.addCase(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "修改测试用例")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid BmOjCaseEdit edit) {
        bmOjCaseBiz.updateCase(edit);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "删除测试用例")
    @GetMapping("/del/{caseId}")
    public Restful<Void> del(@PathVariable("caseId") Long caseId) {
        bmOjCaseBiz.delCase(caseId);
        return Restful.SUCCESS().build();
    }

}
