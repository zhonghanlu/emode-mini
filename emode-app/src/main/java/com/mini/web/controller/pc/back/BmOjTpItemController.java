package com.mini.web.controller.pc.back;


import com.mini.biz.pc.BmOjTpItemBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.request.pc.BmOjTpItemRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * <p>
 * 试卷从表 前端控制器
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Tag(name = "试卷详细问题操作", description = "试卷详细问题操作")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-tp-item")
public class BmOjTpItemController {

    private final BmOjTpItemBiz bmOjTpItemBiz;

    @OptLog
    @Operation(summary = "新增试卷问题")
    @PostMapping("/add")
    public Restful<Void> add(@RequestBody @Valid BmOjTpItemRequest request) {
        bmOjTpItemBiz.add(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "删除试卷问题")
    @GetMapping("/del/{paperId}/{problemId}")
    public Restful<Void> del(@PathVariable("paperId") Long paperId, @PathVariable("problemId") Long problemId) {
        bmOjTpItemBiz.del(paperId, problemId);
        return Restful.SUCCESS().build();
    }
}
