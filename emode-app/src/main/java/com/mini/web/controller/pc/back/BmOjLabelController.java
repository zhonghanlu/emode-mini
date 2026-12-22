package com.mini.web.controller.pc.back;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.pc.BmOjLabelBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.edit.pc.BmOjLabelEdit;
import com.mini.pojo.model.query.pc.BmOjLabelQuery;
import com.mini.pojo.model.request.pc.BmOjLabelRequest;
import com.mini.pojo.model.vo.pc.BmOjLabelVo;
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
 * 题目标签值 前端控制器
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
@Tag(name = "标签管理", description = "标签管理")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/bm-oj-label")
public class BmOjLabelController {

    private final BmOjLabelBiz bmOjLabelBiz;

    @Operation(summary = "标签列表")
    @GetMapping("/page")
    public Restful<IPage<BmOjLabelVo>> page(@ParameterObject BmOjLabelQuery query) {
        return Restful.OBJECT(bmOjLabelBiz.page(query)).build();
    }

    @OptLog
    @Operation(summary = "新增标签")
    @PostMapping("/add")
    public Restful<Void> add(@RequestBody @Valid BmOjLabelRequest request) {
        bmOjLabelBiz.add(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "删除标签")
    @GetMapping("/del/{labelId}")
    public Restful<Void> del(@PathVariable("labelId") Long labelId) {
        bmOjLabelBiz.del(labelId);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "修改标签")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid BmOjLabelEdit edit) {
        bmOjLabelBiz.update(edit);
        return Restful.SUCCESS().build();
    }

    @Operation(summary = "标签详情")
    @GetMapping("/detail/{labelId}")
    public Restful<BmOjLabelVo> detail(@PathVariable("labelId") Long labelId) {
        return Restful.OBJECT(bmOjLabelBiz.detail(labelId)).build();
    }

    @Operation(summary = "标签查询By分类id")
    @GetMapping("/label-list/{categoryId}")
    public Restful<List<BmOjLabelVo>> labelList(@PathVariable("categoryId") Long categoryId) {
        return Restful.OBJECT(bmOjLabelBiz.labelList(categoryId)).build();
    }
}
