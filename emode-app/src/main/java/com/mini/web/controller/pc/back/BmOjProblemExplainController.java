package com.mini.web.controller.pc.back;


import com.mini.biz.pc.BmOjProblemExplainBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.edit.pc.BmOjProblemExplainEdit;
import com.mini.pojo.model.request.pc.BmOjProblemExplainRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * <p>
 * 题解表 前端控制器
 * </p>
 *
 * @author zhl
 * @since 2025-06-17
 */
@Tag(name = "题解操作", description = "题解操作")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-problem-explain")
public class BmOjProblemExplainController {

    private final BmOjProblemExplainBiz bmOjProblemExplainBiz;

    @OptLog
    @Operation(summary = "新增题解")
    @PostMapping("/add")
    public Restful<Void> add(@RequestBody @Valid BmOjProblemExplainRequest request) {
        bmOjProblemExplainBiz.add(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "修改题解")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid BmOjProblemExplainEdit edit) {
        bmOjProblemExplainBiz.update(edit);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "删除题解")
    @GetMapping("/del/{explainId}")
    public Restful<Void> del(@PathVariable("explainId") Long explainId) {
        bmOjProblemExplainBiz.del(explainId);
        return Restful.SUCCESS().build();
    }

}
