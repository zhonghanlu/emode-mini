package com.mini.web.controller.pc.web;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.pc.BmOjSubmitHistoryBiz;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.query.pc.BmOjSubmitHistoryPaper;
import com.mini.pojo.model.query.pc.BmOjSubmitHistoryQuery;
import com.mini.pojo.model.vo.pc.BmOjSubmitHistoryDetailVo;
import com.mini.pojo.model.vo.pc.BmOjSubmitHistoryPaperDetailVo;
import com.mini.pojo.model.vo.pc.BmOjSubmitHistoryVo;
import com.mini.pojo.model.vo.pc.BmOjSubmitPaperHistoryVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhl
 * @create 2025/6/19 14:47
 */
@Tag(name = "提交记录", description = "提交记录")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-submit-history")
public class BmOJSubmitHistoryController {

    private final BmOjSubmitHistoryBiz bmOjSubmitHistoryBiz;

    @Operation(summary = "题目提交记录")
    @GetMapping("/page")
    public Restful<IPage<BmOjSubmitHistoryVo>> submitHistoryPage(@ParameterObject BmOjSubmitHistoryQuery query) {
        return Restful.OBJECT(bmOjSubmitHistoryBiz.submitHistoryPage(query)).build();
    }

    @Operation(summary = "题目提交记录详情")
    @GetMapping("/detail/{submitId}/{problemId}")
    public Restful<BmOjSubmitHistoryDetailVo> detail(@PathVariable("submitId") Long submitId, @PathVariable("problemId") Long problemId) {
        return Restful.OBJECT(bmOjSubmitHistoryBiz.detail(submitId, problemId)).build();
    }

    @Operation(summary = "试卷提交记录")
    @GetMapping("/paper-page")
    public Restful<IPage<BmOjSubmitPaperHistoryVo>> submitPaperHistoryPage(@ParameterObject BmOjSubmitHistoryQuery query) {
        return Restful.OBJECT(bmOjSubmitHistoryBiz.submitPaperHistoryPage(query)).build();
    }

    @Operation(summary = "试卷提交记录详情")
    @GetMapping("/paper-detail")
    public Restful<BmOjSubmitHistoryPaperDetailVo> paperDetail(@ParameterObject BmOjSubmitHistoryPaper query) {
        return Restful.OBJECT(bmOjSubmitHistoryBiz.paperDetail(query)).build();
    }

}
