package com.mini.web.controller.pc.web;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.pc.BmOjTestPaperBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.annotation.RepeatSubmit;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.edit.pc.BmOjTestPaperTempEdit;
import com.mini.pojo.model.query.pc.BmOjHandoutHomeworkQuery;
import com.mini.pojo.model.query.pc.BmOjHomeworkQuery;
import com.mini.pojo.model.request.pc.BmOjTestPaperSubmitRequest;
import com.mini.pojo.model.request.pc.BmOjTestPaperTempRequest;
import com.mini.pojo.model.vo.pc.BmOjHandoutHomeworkVo;
import com.mini.pojo.model.vo.pc.BmOjStuPaperTempVo;
import com.mini.pojo.model.vo.pc.BmOjTestPaperSelfVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 试卷表 前端控制器
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Tag(name = "试卷web端操作", description = "试卷web端操作")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-test-paper")
public class BmOjTestPaperWebController {

    private final BmOjTestPaperBiz bmOjTestPaperBiz;

    @Operation(summary = "学生的作业")
    @GetMapping("/stu-homework")
    public Restful<IPage<BmOjTestPaperSelfVo>> stuHomework(@ParameterObject BmOjHomeworkQuery query) {
        return Restful.OBJECT(bmOjTestPaperBiz.stuHomework(query)).build();
    }

    @Operation(summary = "课堂讲义与作业")
    @GetMapping("/stu-handout-homework")
    public Restful<IPage<BmOjHandoutHomeworkVo>> handoutHomework(@ParameterObject BmOjHandoutHomeworkQuery query) {
        return Restful.OBJECT(bmOjTestPaperBiz.handoutHomework(query)).build();
    }

    @Operation(summary = "试卷草稿获取")
    @GetMapping("/temp-get/{onlyRelationId}/{paperId}")
    public Restful<List<BmOjStuPaperTempVo>> tempGet(@PathVariable("onlyRelationId") Long onlyRelationId, @PathVariable("paperId") Long paperId) {
        return Restful.OBJECT(bmOjTestPaperBiz.tempGet(onlyRelationId, paperId)).build();
    }

    @OptLog
    @Operation(summary = "试卷草稿保存")
    @PostMapping("/temp-save")
    public Restful<Void> tempSave(@RequestBody @Valid BmOjTestPaperTempRequest request) {
        bmOjTestPaperBiz.tempSave(request);
        return Restful.SUCCESS().build();
    }

    /**
     * 前端暂不处理更新问题，后端保存时统一删除之前的草稿
     */
    @OptLog
    @Operation(summary = "试卷草稿更新")
    @PostMapping("/temp-edit")
    public Restful<Void> tempEdit(@RequestBody @Valid BmOjTestPaperTempEdit edit) {
        bmOjTestPaperBiz.tempEdit(edit);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @RepeatSubmit(interval = 1000, message = "已提交试卷，请稍等")
    @Operation(summary = "试卷提交")
    @PostMapping("/submit")
    public Restful<Void> submit(@RequestBody @Valid BmOjTestPaperSubmitRequest request) {
        bmOjTestPaperBiz.submit(request);
        return Restful.SUCCESS().build();
    }
}
