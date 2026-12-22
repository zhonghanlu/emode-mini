package com.emode.web.controller.example;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.common.annotation.OptLog;
import com.emode.common.utils.webmvc.Restful;
import com.emode.biz.example.DemoItemBiz;
import com.emode.example.demo.model.edit.DemoItemEdit;
import com.emode.example.demo.model.query.DemoItemQuery;
import com.emode.example.demo.model.request.DemoItemRequest;
import com.emode.example.demo.model.vo.DemoItemVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

/**
 * CRUD 模板示例接口
 * 新增业务模块时可直接复制本模块的 entity/mapper/service/biz/controller 结构。
 */
@Tag(name = "CRUD模板示例")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/example/demo-item")
public class DemoItemController {

    private final DemoItemBiz demoItemBiz;

    @OptLog
    @SaCheckPermission("example:demo:add")
    @Operation(summary = "新增")
    @PostMapping("/add")
    public Restful<Void> add(@RequestBody @Valid DemoItemRequest request) {
        demoItemBiz.add(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @SaCheckPermission("example:demo:edit")
    @Operation(summary = "修改")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid DemoItemEdit edit) {
        demoItemBiz.update(edit);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @SaCheckPermission("example:demo:remove")
    @Operation(summary = "删除")
    @PostMapping("/del")
    public Restful<Void> del(@RequestParam("id") Long id) {
        demoItemBiz.del(id);
        return Restful.SUCCESS().build();
    }

    @SaCheckPermission("example:demo:query")
    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Restful<IPage<DemoItemVo>> page(@ParameterObject DemoItemQuery query) {
        return Restful.OBJECT(demoItemBiz.page(query)).build();
    }

    @SaCheckPermission("example:demo:query")
    @Operation(summary = "详情")
    @GetMapping("/detail/{id}")
    public Restful<DemoItemVo> detail(@PathVariable("id") Long id) {
        return Restful.OBJECT(demoItemBiz.detail(id)).build();
    }

    @OptLog
    @SaCheckPermission("example:demo:add")
    @Operation(summary = "文件上传示例")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Restful<Long> upload(@RequestParam("file") MultipartFile file) {
        return Restful.OBJECT(demoItemBiz.upload(file)).build();
    }
}
