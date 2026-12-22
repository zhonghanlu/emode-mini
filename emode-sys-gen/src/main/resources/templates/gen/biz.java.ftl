package ${bizPackage};

import com.baomidou.mybatisplus.core.metadata.IPage;
import ${packageName}.mapperstruct.${className}StructMapper;
import ${packageName}.model.dto.${className}DTO;
import ${packageName}.model.edit.${className}Edit;
import ${packageName}.model.query.${className}Query;
import ${packageName}.model.request.${className}Request;
import ${packageName}.model.vo.${className}Vo;
import ${packageName}.service.I${className}Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * ${functionName}业务编排
 *
 * @author ${author}
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ${className}Biz {

    private final I${className}Service ${businessName}Service;

    /**
     * 新增
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(${className}Request request) {
        ${className}DTO dto = ${className}StructMapper.INSTANCE.request2Dto(request);
        ${businessName}Service.insert(dto);
    }

    /**
     * 修改
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(${className}Edit edit) {
        ${className}DTO dto = ${className}StructMapper.INSTANCE.edit2Dto(edit);
        ${businessName}Service.update(dto);
    }

    /**
     * 删除
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(long id) {
        ${businessName}Service.del(id);
    }

    /**
     * 分页
     */
    public IPage<${className}Vo> page(${className}Query query) {
        return ${businessName}Service.selectPage(query).convert(${className}StructMapper.INSTANCE::dto2Vo);
    }

    /**
     * 详情
     */
    public ${className}Vo detail(long id) {
        return ${className}StructMapper.INSTANCE.dto2Vo(${businessName}Service.getById(id));
    }
}
