package com.mini.web.controller.pc.web;


import com.mini.biz.pc.BmOjProblemBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.enums.str.LanguageOj;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.request.pc.BmOJSubmitOperateRequest;
import com.mini.pojo.model.request.pc.BmOJSubmitOptionRequest;
import com.mini.pojo.model.vo.pc.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 问题表 前端控制器
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Tag(name = "问题判定", description = "问题判定")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-problem")
public class BmOjProblemWebController {

    private final BmOjProblemBiz bmOjProblemBiz;

    @OptLog
    @Operation(summary = "选择题提交")
    @PostMapping("/submit-option")
    public Restful<BmOJSubmitOptionVo> submitOption(@RequestBody @Valid BmOJSubmitOptionRequest request) {
        return Restful.OBJECT(bmOjProblemBiz.submitOption(request)).build();
    }

    @OptLog
    @Operation(summary = "编程题提交")
    @PostMapping("/submit-operate")
    public Restful<BmOJSubmitOperateVo> submitOperate(@RequestBody @Valid BmOJSubmitOperateRequest request) {
        return Restful.OBJECT(bmOjProblemBiz.submitOperate(request)).build();
    }

    @OptLog
    @Operation(summary = "编程题测试运行")
    @PostMapping("/submit-test-operate")
    public Restful<BmOJSubmitOperateVo> submitTestOperate(@RequestBody @Valid BmOJSubmitOperateRequest request) {
        return Restful.OBJECT(bmOjProblemBiz.submitTestOperate(request)).build();
    }

    @Operation(summary = "提交结果获取")
    @GetMapping("/submit-res/{submitId}")
    public Restful<BmOJSubmitOperateVo> submitRes(@PathVariable("submitId") String submitId) {
        return Restful.OBJECT(bmOjProblemBiz.submitRes(submitId)).build();
    }

    @Operation(summary = "语言模版获取")
    @GetMapping("/language-template")
    public Restful<BmOjLanguageTemplateVo> languageTemplate(LanguageOj languageOj) {
        return Restful.OBJECT(bmOjProblemBiz.languageTemplate(languageOj)).build();
    }

    @Operation(summary = "所有语言模版获取")
    @GetMapping("/language-template-all")
    public Restful<List<BmOjLanguageTemplateVo>> languageTemplateAll() {
        return Restful.OBJECT(bmOjProblemBiz.languageTemplateAll()).build();
    }

    @Operation(summary = "问题详情")
    @GetMapping("/web-detail/{problemId}")
    public Restful<BmOjProblemVo> detail(@PathVariable("problemId") Long problemId) {
        BmOjProblemVo bmOjProblemVo = bmOjProblemBiz.detail(problemId);
        // 普通题目
        BmOjProblemVo.SimpleProblemVo simpleProblemVo = bmOjProblemVo.getSimpleProblemVo();
        if (Objects.nonNull(simpleProblemVo)) {
            // 隐藏答案
            simpleProblemVo.setBmOjAnswerDetailVoList(null);
        }
        // 操作题目，限制case显示
        BmOjProblemVo.OperationProblemVo operationProblemVo = bmOjProblemVo.getOperationProblemVo();
        if (Objects.nonNull(operationProblemVo)) {
            List<BmOjCaseDetailVo> bmOjCaseDetailVoList = operationProblemVo.getBmOjCaseDetailVoList();
            bmOjCaseDetailVoList = bmOjCaseDetailVoList.size() > 3 ? bmOjCaseDetailVoList.subList(0, 3) : bmOjCaseDetailVoList;
            operationProblemVo.setBmOjCaseDetailVoList(bmOjCaseDetailVoList);
        }
        return Restful.OBJECT(bmOjProblemVo).build();
    }

    @Operation(summary = "首页部分数据渲染")
    @GetMapping("/index")
    public Restful<BmOjIndexVo> index() {
        return Restful.OBJECT(bmOjProblemBiz.index()).build();
    }
}
