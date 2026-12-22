package com.mini.web.controller.pc.back;


import cn.dev33.satoken.annotation.SaIgnore;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.pc.BmOjProblemBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.edit.pc.BmOjProblemEdit;
import com.mini.pojo.model.query.pc.BmOjProblemQuery;
import com.mini.pojo.model.request.pc.BmOjProblemRequest;
import com.mini.pojo.model.vo.pc.BmOjProblemExplainVo;
import com.mini.pojo.model.vo.pc.BmOjProblemLabelVo;
import com.mini.pojo.model.vo.pc.BmOjProblemVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 问题表 前端控制器
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Tag(name = "问题管理", description = "问题管理")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-problem")
public class BmOjProblemController {

    private final BmOjProblemBiz bmOjProblemBiz;

    @Operation(summary = "问题列表")
    @GetMapping("/page")
    public Restful<IPage<BmOjProblemLabelVo>> page(@ParameterObject BmOjProblemQuery query) {
        return Restful.OBJECT(bmOjProblemBiz.page(query)).build();
    }

    @OptLog
    @Operation(summary = "新增问题")
    @PostMapping("/add")
    public Restful<Void> add(@RequestBody @Valid BmOjProblemRequest request) {
        bmOjProblemBiz.add(request);
        return Restful.SUCCESS().build();
    }

    /**
     * 未优化版本 TODO：不支持大批量导入
     */
    @SaIgnore
    @Operation(summary = "导入问题-操作题")
    @PostMapping(value = "/import-problem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Restful<Void> importProblem(@RequestParam("file") MultipartFile file) {
        bmOjProblemBiz.importProblem(file);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "删除问题")
    @GetMapping("/del/{problemId}")
    public Restful<Void> del(@PathVariable("problemId") Long problemId) {
        bmOjProblemBiz.del(problemId);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "修改问题基本信息")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid BmOjProblemEdit edit) {
        bmOjProblemBiz.update(edit);
        return Restful.SUCCESS().build();
    }

    @Operation(summary = "问题详情")
    @GetMapping("/detail/{problemId}")
    public Restful<BmOjProblemVo> detail(@PathVariable("problemId") Long problemId) {
        return Restful.OBJECT(bmOjProblemBiz.detail(problemId)).build();
    }

    @OptLog
    @Operation(summary = "修改问题状态")
    @GetMapping("/update-status/{problemId}/{problemStatus}")
    public Restful<Void> updateStatus(@PathVariable("problemId") Long problemId, @PathVariable("problemStatus") YesOrNo problemStatus) {
        bmOjProblemBiz.updateStatus(problemId, problemStatus);
        return Restful.SUCCESS().build();
    }

    @Operation(summary = "获取问题题解")
    @GetMapping("/problem-explain/{problemId}")
    public Restful<List<BmOjProblemExplainVo>> problemExplain(@PathVariable("problemId") Long problemId) {
        return Restful.OBJECT(bmOjProblemBiz.problemExplain(problemId)).build();
    }
}
