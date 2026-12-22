package ${packageName}.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.emode.common.constant.ErrorCodeConstant;
import com.emode.common.enums.number.Delete;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.common.utils.mybatis.CommonMybatisUtil;
import com.emode.common.utils.webmvc.IDGenerator;
import ${packageName}.entity.${className};
import ${packageName}.mapper.${className}Mapper;
import ${packageName}.mapperstruct.${className}StructMapper;
import ${packageName}.model.dto.${className}DTO;
import ${packageName}.model.query.${className}Query;
import ${packageName}.service.I${className}Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
<#if hasLikeQuery>
import org.apache.commons.lang3.StringUtils;
</#if>
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * ${functionName}服务实现
 *
 * @author ${author}
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ${className}ServiceImpl implements I${className}Service {

    private final ${className}Mapper ${businessName}Mapper;

    @Override
    public void insert(${className}DTO dto) {
        dto.set${pkColumn.propertyUpper}(IDGenerator.next());
        ${className} entity = ${className}StructMapper.INSTANCE.dto2Entity(dto);
        entity.setDelFlag(Delete.NO);
        if (${businessName}Mapper.insert(entity) <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }
    }

    @Override
    public void update(${className}DTO dto) {
        ${className} exist = CommonMybatisUtil.getById(dto.get${pkColumn.propertyUpper}(), ${businessName}Mapper);
        if (Objects.isNull(exist)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前id不存在");
        }
        ${className} entity = ${className}StructMapper.INSTANCE.dto2Entity(dto);
        if (${businessName}Mapper.updateById(entity) <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "修改失败");
        }
    }

    @Override
    public void del(long id) {
        ${className} exist = CommonMybatisUtil.getById(id, ${businessName}Mapper);
        if (Objects.isNull(exist)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前id不存在");
        }
        exist.setDelFlag(Delete.YES);
        if (${businessName}Mapper.updateById(exist) <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public IPage<${className}DTO> selectPage(${className}Query query) {
        LambdaQueryWrapper<${className}> wrapper = Wrappers.lambdaQuery(${className}.class);
        wrapper.eq(${className}::getDelFlag, Delete.NO)
<#list queryColumns as col>
<#if col.string>
                .like(StringUtils.isNotBlank(query.get${col.propertyUpper}()), ${className}::get${col.propertyUpper}, query.get${col.propertyUpper}())
<#else>
                .eq(Objects.nonNull(query.get${col.propertyUpper}()), ${className}::get${col.propertyUpper}, query.get${col.propertyUpper}())
</#if>
</#list>
                .orderByDesc(${className}::getCreateTime);
        IPage<${className}> page = ${businessName}Mapper.selectPage(query.build(), wrapper);
        return page.convert(${className}StructMapper.INSTANCE::entity2Dto);
    }

    @Override
    public ${className}DTO getById(long id) {
        ${className} entity = CommonMybatisUtil.getById(id, ${businessName}Mapper);
        if (Objects.isNull(entity)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前id不存在");
        }
        return ${className}StructMapper.INSTANCE.entity2Dto(entity);
    }
}
