package com.emode.web.controller.sys.gen;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.biz.gen.SysGenBiz;
import com.emode.common.utils.webmvc.Restful;
import com.emode.gen.model.query.GenTableQuery;
import com.emode.gen.model.request.GenConfigRequest;
import com.emode.gen.model.vo.GenColumnVo;
import com.emode.gen.model.vo.GenPreviewVo;
import com.emode.gen.model.vo.GenTableVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * 代码生成接口
 */
@Tag(name = "代码生成")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/sys-gen")
public class SysGenController {

    private final SysGenBiz sysGenBiz;

    @SaCheckPermission("system:gen:query")
    @Operation(summary = "数据库表分页")
    @GetMapping("/table/page")
    public Restful<IPage<GenTableVo>> tablePage(@ParameterObject GenTableQuery query) {
        return Restful.OBJECT(sysGenBiz.tablePage(query)).build();
    }

    @SaCheckPermission("system:gen:query")
    @Operation(summary = "表字段列表")
    @GetMapping("/column/list")
    public Restful<List<GenColumnVo>> columnList(@RequestParam("tableName") String tableName) {
        return Restful.OBJECT(sysGenBiz.columnList(tableName)).build();
    }

    @SaCheckPermission("system:gen:query")
    @Operation(summary = "预览生成代码")
    @PostMapping("/preview")
    public Restful<List<GenPreviewVo>> preview(@RequestBody @Valid GenConfigRequest request) {
        return Restful.OBJECT(sysGenBiz.preview(request)).build();
    }

    @SaCheckPermission("system:gen:download")
    @Operation(summary = "下载生成代码")
    @PostMapping("/download")
    public void download(@RequestBody @Valid GenConfigRequest request, HttpServletResponse response) throws IOException {
        byte[] data = sysGenBiz.download(request);
        String fileName = request.getTableName().replaceAll("[^a-zA-Z0-9_-]", "_") + ".zip";
        response.setContentType("application/zip");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        response.setContentLength(data.length);
        response.getOutputStream().write(data);
        response.flushBuffer();
    }
}
