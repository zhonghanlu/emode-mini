package com.emode.gen.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.common.constant.ErrorCodeConstant;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.gen.engine.GenCodeBuilder;
import com.emode.gen.mapper.GenTableMapper;
import com.emode.gen.model.dto.GenCodeDTO;
import com.emode.gen.model.dto.GenColumnDTO;
import com.emode.gen.model.dto.GenConfigDTO;
import com.emode.gen.model.dto.GenTableDTO;
import com.emode.gen.model.query.GenTableQuery;
import com.emode.gen.service.IGenService;
import com.emode.gen.utils.GenUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 代码生成服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GenServiceImpl implements IGenService {

    private static final Pattern PACKAGE_PATTERN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*(\\.[a-zA-Z_][a-zA-Z0-9_]*)*$");
    private static final Pattern IDENTIFIER_PATTERN = Pattern.compile("^[a-zA-Z][a-zA-Z0-9]*$");
    private static final Pattern PERMISSION_PATTERN = Pattern.compile("^[a-zA-Z0-9:_\\-]+$");
    private static final Pattern API_PATH_PATTERN = Pattern.compile("^/[a-zA-Z0-9_\\-/]+$");

    private final GenTableMapper genTableMapper;

    private final GenCodeBuilder genCodeBuilder;

    @Override
    public IPage<GenTableDTO> selectTablePage(GenTableQuery query) {
        return genTableMapper.selectTablePage(query, query.build());
    }

    @Override
    public List<GenColumnDTO> selectColumns(String tableName) {
        if (StringUtils.isBlank(tableName)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "表名不可为空");
        }
        GenTableDTO table = genTableMapper.selectTable(tableName);
        if (Objects.isNull(table)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "表不存在：" + tableName);
        }
        return genTableMapper.selectColumns(tableName);
    }

    @Override
    public List<GenCodeDTO> preview(GenConfigDTO config) {
        normalizeConfig(config);
        return buildCode(config);
    }

    @Override
    public byte[] download(GenConfigDTO config) {
        normalizeConfig(config);
        List<GenCodeDTO> files = buildCode(config);
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             ZipOutputStream zip = new ZipOutputStream(out, StandardCharsets.UTF_8)) {
            for (GenCodeDTO file : files) {
                zip.putNextEntry(new ZipEntry(file.getFilePath()));
                zip.write(file.getContent().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
            zip.finish();
            return out.toByteArray();
        } catch (IOException e) {
            log.error("代码生成压缩失败", e);
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "代码生成失败：" + e.getMessage());
        }
    }

    private List<GenCodeDTO> buildCode(GenConfigDTO config) {
        GenTableDTO table = genTableMapper.selectTable(config.getTableName());
        if (Objects.isNull(table)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "表不存在：" + config.getTableName());
        }
        List<GenColumnDTO> columns = genTableMapper.selectColumns(config.getTableName());
        return genCodeBuilder.build(config, table, columns);
    }

    /**
     * 补齐默认配置并做基础校验
     */
    private void normalizeConfig(GenConfigDTO config) {
        if (Objects.isNull(config) || StringUtils.isBlank(config.getTableName())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "表名不可为空");
        }
        config.setTableName(config.getTableName().trim());
        config.setModuleName(StringUtils.trim(config.getModuleName()));
        config.setBusinessName(StringUtils.trim(config.getBusinessName()));
        if (!isValidClassName(config.getModuleName())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "模块名格式有误");
        }
        if (!isValidClassName(config.getBusinessName())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "业务名格式有误");
        }
        if (StringUtils.isBlank(config.getClassName())) {
            config.setClassName(GenUtils.toPascalCase(config.getBusinessName()));
        } else {
            config.setClassName(config.getClassName().trim());
        }
        if (!isValidClassName(config.getClassName())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "类名格式有误");
        }
        if (StringUtils.isBlank(config.getPackageName())) {
            config.setPackageName("com.emode." + config.getModuleName() + "." + config.getBusinessName());
        } else {
            config.setPackageName(config.getPackageName().trim());
        }
        if (!PACKAGE_PATTERN.matcher(config.getPackageName()).matches()) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "包名格式有误");
        }
        if (StringUtils.isBlank(config.getPermissionPrefix())) {
            config.setPermissionPrefix(config.getModuleName() + ":" + config.getBusinessName());
        } else {
            config.setPermissionPrefix(config.getPermissionPrefix().trim());
        }
        if (!PERMISSION_PATTERN.matcher(config.getPermissionPrefix()).matches()) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "权限前缀格式有误");
        }
        if (StringUtils.isBlank(config.getApiPath())) {
            config.setApiPath("/" + config.getModuleName() + "/" + GenUtils.toKebabCase(config.getBusinessName()));
        } else {
            String apiPath = config.getApiPath().trim();
            if (!apiPath.startsWith("/")) {
                apiPath = "/" + apiPath;
            }
            if (apiPath.endsWith("/")) {
                apiPath = apiPath.substring(0, apiPath.length() - 1);
            }
            config.setApiPath(apiPath);
        }
        if (!API_PATH_PATTERN.matcher(config.getApiPath()).matches()) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "接口路径格式有误");
        }
        if (StringUtils.isBlank(config.getAuthor())) {
            config.setAuthor("emode");
        }
    }

    private boolean isValidClassName(String value) {
        return StringUtils.isNotBlank(value) && IDENTIFIER_PATTERN.matcher(value).matches();
    }
}
