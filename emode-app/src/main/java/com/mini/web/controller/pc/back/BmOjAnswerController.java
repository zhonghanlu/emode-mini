package com.mini.web.controller.pc.back;

import com.mini.biz.pc.BmOjAnswerBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.edit.pc.BmOjAnswerEdit;
import com.mini.pojo.model.request.pc.BmOjAnswerRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * @author zhl
 * @create 2025/4/22 16:57
 */
@Tag(name = "答案管理", description = "答案管理")
@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-answer")
public class BmOjAnswerController {

    private final BmOjAnswerBiz bmOjAnswerBiz;

    @OptLog
    @Operation(summary = "新增答案")
    @PostMapping("/add")
    public Restful<Void> add(@RequestBody @Valid BmOjAnswerRequest request) {
        bmOjAnswerBiz.addAnswer(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "修改答案")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid BmOjAnswerEdit edit) {
        bmOjAnswerBiz.updateAnswer(edit);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "删除答案")
    @GetMapping("/del/{answerId}")
    public Restful<Void> del(@PathVariable("answerId") Long answerId) {
        bmOjAnswerBiz.delAnswer(answerId);
        return Restful.SUCCESS().build();
    }
}
