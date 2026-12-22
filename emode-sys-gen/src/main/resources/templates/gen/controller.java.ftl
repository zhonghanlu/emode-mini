package ${controllerPackage};

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.biz.${moduleName}.${className}Biz;
import com.emode.common.annotation.OptLog;
import com.emode.common.utils.webmvc.Restful;
import ${packageName}.model.edit.${className}Edit;
import ${packageName}.model.query.${className}Query;
import ${packageName}.model.request.${className}Request;
import ${packageName}.model.vo.${className}Vo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * ${functionName}接口
 *
 * @author ${author}
 */
@Tag(name = "${functionName}")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("${apiPath}")
public class ${className}Controller {

    private final ${className}Biz ${businessName}Biz;

    @OptLog
    @SaCheckPermission("${permissionPrefix}:add")
    @Operation(summary = "新增")
    @PostMapping("/add")
    public Restful<Void> add(@RequestBody @Valid ${className}Request request) {
        ${businessName}Biz.add(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @SaCheckPermission("${permissionPrefix}:edit")
    @Operation(summary = "修改")
    @PostMapping("/update")
    public Restful<Void> update(@RequestBody @Valid ${className}Edit edit) {
        ${businessName}Biz.update(edit);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @SaCheckPermission("${permissionPrefix}:remove")
    @Operation(summary = "删除")
    @PostMapping("/del")
    public Restful<Void> del(@RequestParam("id") Long id) {
        ${businessName}Biz.del(id);
        return Restful.SUCCESS().build();
    }

    @SaCheckPermission("${permissionPrefix}:query")
    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Restful<IPage<${className}Vo>> page(@ParameterObject ${className}Query query) {
        return Restful.OBJECT(${businessName}Biz.page(query)).build();
    }

    @SaCheckPermission("${permissionPrefix}:query")
    @Operation(summary = "详情")
    @GetMapping("/detail/{id}")
    public Restful<${className}Vo> detail(@PathVariable("id") Long id) {
        return Restful.OBJECT(${businessName}Biz.detail(id)).build();
    }
}
