package com.mini.web.controller.pc.back;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.pc.BmOjTestPaperBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.edit.pc.BmOjTestPaperEdit;
import com.mini.pojo.model.query.pc.BmOjTestPaperQuery;
import com.mini.pojo.model.request.pc.BmOjTestPaperRequest;
import com.mini.pojo.model.vo.pc.BmOjTestPaperDetailVo;
import com.mini.pojo.model.vo.pc.BmOjTestPaperVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * <p>
 * 试卷表 前端控制器
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Tag(name = "试卷管理", description = "试卷管理")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-test-paper")
public class BmOjTestPaperController {

    private final BmOjTestPaperBiz bmOjTestPaperBiz;

    @Operation(summary = "试卷列表")
    @GetMapping("/page")
    public Restful<IPage<BmOjTestPaperVo>> page(@ParameterObject BmOjTestPaperQuery query) {
        return Restful.OBJECT(bmOjTestPaperBiz.page(query)).build();
    }

    @OptLog
    @Operation(summary = "新增试卷")
    @PostMapping("/add")
    public Restful<Void> add(@RequestBody @Valid BmOjTestPaperRequest request) {
        bmOjTestPaperBiz.add(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "删除试卷")
    @GetMapping("/del/{paperId}")
    public Restful<Void> del(@PathVariable("paperId") Long paperId) {
        bmOjTestPaperBiz.del(paperId);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "修改试卷基本信息")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid BmOjTestPaperEdit edit) {
        bmOjTestPaperBiz.update(edit);
        return Restful.SUCCESS().build();
    }

    @Operation(summary = "试卷详情")
    @GetMapping("/detail/{paperId}")
    public Restful<BmOjTestPaperDetailVo> detail(@PathVariable("paperId") Long paperId) {
        return Restful.OBJECT(bmOjTestPaperBiz.detail(paperId)).build();
    }
}
