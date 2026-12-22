package com.mini.web.controller.pc.back;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.pc.BmOjCategoryBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.edit.pc.BmOjCategoryEdit;
import com.mini.pojo.model.query.pc.BmOjCategoryQuery;
import com.mini.pojo.model.request.pc.BmOjCategoryRequest;
import com.mini.pojo.model.vo.pc.BmOjCategoryVo;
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
 * 题目的分类标签 前端控制器
 * </p>
 *
 * @author zhl
 * @since 2025-04-18
 */
@Tag(name = "分类管理", description = "分类管理")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/bm-oj-category")
public class BmOjCategoryController {

    private final BmOjCategoryBiz bmOjCategoryBiz;

    @Operation(summary = "分类列表")
    @GetMapping("/page")
    public Restful<IPage<BmOjCategoryVo>> page(@ParameterObject BmOjCategoryQuery query) {
        return Restful.OBJECT(bmOjCategoryBiz.page(query)).build();
    }

    @OptLog
    @Operation(summary = "新增分类")
    @PostMapping("/add")
    public Restful<Void> add(@RequestBody @Valid BmOjCategoryRequest request) {
        bmOjCategoryBiz.add(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "删除分类")
    @GetMapping("/del/{categoryId}")
    public Restful<Void> del(@PathVariable("categoryId") Long categoryId) {
        bmOjCategoryBiz.del(categoryId);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "修改分类")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid BmOjCategoryEdit edit) {
        bmOjCategoryBiz.update(edit);
        return Restful.SUCCESS().build();
    }

    @Operation(summary = "分类详情")
    @GetMapping("/detail/{categoryId}")
    public Restful<BmOjCategoryVo> detail(@PathVariable("categoryId") Long categoryId) {
        return Restful.OBJECT(bmOjCategoryBiz.detail(categoryId)).build();
    }

    @Operation(summary = "分类树")
    @GetMapping("/tree")
    public Restful<List<BmOjCategoryVo>> tree() {
        return Restful.OBJECT(bmOjCategoryBiz.tree()).build();
    }

}
