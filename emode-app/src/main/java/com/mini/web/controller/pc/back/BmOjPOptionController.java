package com.mini.web.controller.pc.back;


import com.mini.biz.pc.BmOjPOptionBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.edit.pc.BmOjPOptionEdit;
import com.mini.pojo.model.request.pc.BmOjOptionDetailRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * <p>
 * 单选、多选、判断选项表
 * 前端控制器
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Tag(name = "非操作题 选项操作", description = "非操作题 选项操作")
@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-p-option")
public class BmOjPOptionController {

    private final BmOjPOptionBiz bmOjPOptionBiz;

    @OptLog
    @Operation(summary = "新增选项")
    @PostMapping("/add")
    public Restful<Long> add(@RequestBody @Valid BmOjOptionDetailRequest request) {
        return Restful.OBJECT(bmOjPOptionBiz.addOption(request)).build();
    }

    @OptLog
    @Operation(summary = "修改选项")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid BmOjPOptionEdit edit) {
        bmOjPOptionBiz.updateOption(edit);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "删除选项")
    @GetMapping("/del/{optionId}")
    public Restful<Void> del(@PathVariable("optionId") Long optionId) {
        bmOjPOptionBiz.delOption(optionId);
        return Restful.SUCCESS().build();
    }

}
