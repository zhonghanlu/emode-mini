package com.emode.gen.engine;

import com.emode.common.constant.ErrorCodeConstant;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.gen.model.dto.GenCodeDTO;
import com.emode.gen.model.dto.GenColumnDTO;
import com.emode.gen.model.dto.GenConfigDTO;
import com.emode.gen.model.dto.GenTableDTO;
import com.emode.gen.utils.GenUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 代码构建器：读取表与字段元数据，按项目现有风格生成前后端代码
 */
@Component
@RequiredArgsConstructor
public class GenCodeBuilder {

    private final GenTemplateEngine templateEngine;

    /**
     * 生成全部代码文件
     */
    public List<GenCodeDTO> build(GenConfigDTO config, GenTableDTO table, List<GenColumnDTO> columns) {
        if (Objects.isNull(table)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "表不存在：" + config.getTableName());
        }
        if (columns == null || columns.isEmpty()) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "表字段不存在：" + config.getTableName());
        }
        GenColumnDTO pkDto = findPkColumn(columns);
        if (Objects.isNull(pkDto)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "表缺少主键：" + config.getTableName());
        }

        ColumnModel pkColumn = buildPkColumn(pkDto);
        List<ColumnModel> businessColumns = new ArrayList<>();
        List<ColumnModel> queryColumns = new ArrayList<>();
        List<ColumnModel> searchColumns = new ArrayList<>();
        List<ColumnModel> formColumns = new ArrayList<>();
        Set<String> columnImports = new LinkedHashSet<>();
        for (GenColumnDTO column : columns) {
            if (column.getColumnName().equalsIgnoreCase(pkDto.getColumnName())) {
                continue;
            }
            if (GenUtils.isAuditColumn(column.getColumnName())) {
                continue;
            }
            ColumnModel model = buildColumn(column);
            businessColumns.add(model);
            if (StringUtils.isNotBlank(model.getJavaImport())) {
                columnImports.add(model.getJavaImport());
            }
            if (model.isQuery()) {
                queryColumns.add(model);
                if (model.isString()) {
                    searchColumns.add(model);
                }
            }
            if (!model.isBlob()) {
                formColumns.add(model);
            }
        }

        String functionName = StringUtils.defaultIfBlank(config.getFunctionName(),
                GenUtils.safeComment(table.getTableComment(), config.getClassName()));
        if (StringUtils.isBlank(functionName)) {
            functionName = config.getClassName();
        }

        Map<String, Object> model = new LinkedHashMap<>();
        model.put("tableName", table.getTableName());
        model.put("tableComment", functionName);
        model.put("className", config.getClassName());
        model.put("businessName", config.getBusinessName());
        model.put("businessId", config.getBusinessName() + "Id");
        model.put("moduleName", config.getModuleName());
        model.put("packageName", config.getPackageName());
        model.put("bizPackage", "com.emode.biz." + config.getModuleName());
        model.put("controllerPackage", "com.emode.web.controller." + config.getModuleName());
        model.put("permissionPrefix", config.getPermissionPrefix());
        model.put("apiPath", config.getApiPath());
        model.put("apiImport", "@/api/" + config.getModuleName() + "/" + config.getBusinessName() + "/" + config.getBusinessName());
        model.put("author", config.getAuthor());
        model.put("functionName", functionName);
        model.put("pkColumn", pkColumn);
        model.put("columns", businessColumns);
        model.put("queryColumns", queryColumns);
        model.put("searchColumns", searchColumns);
        model.put("formColumns", formColumns);
        model.put("columnImports", new ArrayList<>(columnImports));
        Set<String> dtoImports = new LinkedHashSet<>(columnImports);
        dtoImports.add("java.time.LocalDateTime");
        model.put("dtoImports", new ArrayList<>(dtoImports));
        boolean hasLikeQuery = queryColumns.stream().anyMatch(ColumnModel::isString);
        model.put("hasLikeQuery", hasLikeQuery);

        String javaRoot = "backend/src/main/java/" + config.getPackageName().replace('.', '/');
        String bizRoot = "backend/src/main/java/com/emode/biz/" + config.getModuleName();
        String controllerRoot = "backend/src/main/java/com/emode/web/controller/" + config.getModuleName();
        String frontApiRoot = "frontend/src/api/" + config.getModuleName() + "/" + config.getBusinessName();
        String frontViewRoot = "frontend/src/views/" + config.getModuleName() + "/" + config.getBusinessName();
        String className = config.getClassName();
        String businessName = config.getBusinessName();

        List<GenCodeDTO> files = new ArrayList<>();
        files.add(renderFile("entity.java.ftl", javaRoot + "/entity/" + className + ".java", "java", model));
        files.add(renderFile("mapper.java.ftl", javaRoot + "/mapper/" + className + "Mapper.java", "java", model));
        files.add(renderFile("structMapper.java.ftl", javaRoot + "/mapperstruct/" + className + "StructMapper.java", "java", model));
        files.add(renderFile("dto.java.ftl", javaRoot + "/model/dto/" + className + "DTO.java", "java", model));
        files.add(renderFile("query.java.ftl", javaRoot + "/model/query/" + className + "Query.java", "java", model));
        files.add(renderFile("request.java.ftl", javaRoot + "/model/request/" + className + "Request.java", "java", model));
        files.add(renderFile("edit.java.ftl", javaRoot + "/model/edit/" + className + "Edit.java", "java", model));
        files.add(renderFile("vo.java.ftl", javaRoot + "/model/vo/" + className + "Vo.java", "java", model));
        files.add(renderFile("service.java.ftl", javaRoot + "/service/I" + className + "Service.java", "java", model));
        files.add(renderFile("serviceImpl.java.ftl", javaRoot + "/service/impl/" + className + "ServiceImpl.java", "java", model));
        files.add(renderFile("biz.java.ftl", bizRoot + "/" + className + "Biz.java", "java", model));
        files.add(renderFile("controller.java.ftl", controllerRoot + "/" + className + "Controller.java", "java", model));
        files.add(renderFile("api.ts.ftl", frontApiRoot + "/" + businessName + ".ts", "ts", model));
        files.add(renderFile("api.d.ts.ftl", frontApiRoot + "/" + businessName + ".d.ts", "ts", model));
        files.add(renderFile("index.vue.ftl", frontViewRoot + "/index.vue", "vue", model));
        files.add(renderFile("AddOrUpdate.vue.ftl", frontViewRoot + "/AddOrUpdate.vue", "vue", model));
        return files;
    }

    private GenColumnDTO findPkColumn(List<GenColumnDTO> columns) {
        for (GenColumnDTO column : columns) {
            if ("id".equalsIgnoreCase(column.getColumnName())) {
                return column;
            }
        }
        for (GenColumnDTO column : columns) {
            if ("PRI".equalsIgnoreCase(column.getColumnKey())) {
                return column;
            }
        }
        return null;
    }

    private ColumnModel buildPkColumn(GenColumnDTO column) {
        ColumnModel model = buildColumn(column);
        return ColumnModel.builder()
                .columnName(model.getColumnName())
                .propertyName(model.getPropertyName())
                .propertyUpper(model.getPropertyUpper())
                .columnComment(model.getColumnComment())
                .columnType(model.getColumnType())
                .dataType(model.getDataType())
                .javaType("Long")
                .javaImport(null)
                .tsType("number")
                .nullable(false)
                .required(false)
                .pk(true)
                .string(false)
                .text(false)
                .number(true)
                .date(false)
                .dateTime(false)
                .bool(false)
                .blob(false)
                .query(false)
                .search(false)
                .build();
    }

    private ColumnModel buildColumn(GenColumnDTO column) {
        String javaType = GenUtils.resolveJavaType(column.getDataType(), column.getColumnType());
        String dataType = StringUtils.defaultString(column.getDataType()).toLowerCase();
        boolean blob = "byte[]".equals(javaType);
        boolean text = isTextType(dataType);
        boolean isString = "String".equals(javaType) && !blob;
        boolean isNumber = "Long".equals(javaType) || "Integer".equals(javaType)
                || "BigDecimal".equals(javaType) || "Double".equals(javaType) || "Float".equals(javaType);
        boolean isBoolean = "Boolean".equals(javaType);
        boolean isDate = "LocalDate".equals(javaType) || "LocalDateTime".equals(javaType) || "LocalTime".equals(javaType);
        boolean dateTime = "LocalDateTime".equals(javaType) || "LocalTime".equals(javaType);
        boolean nullable = !"NO".equalsIgnoreCase(column.getIsNullable());
        boolean autoIncrement = StringUtils.containsIgnoreCase(column.getExtra(), "auto_increment");
        boolean required = !nullable && StringUtils.isBlank(column.getColumnDefault()) && !autoIncrement;
        boolean query = !text && !blob && !"json".equals(dataType);
        String comment = GenUtils.safeComment(column.getColumnComment(), column.getColumnName());
        String propertyName = GenUtils.toCamelCase(column.getColumnName());
        return ColumnModel.builder()
                .columnName(column.getColumnName())
                .propertyName(propertyName)
                .propertyUpper(Character.toUpperCase(propertyName.charAt(0)) + propertyName.substring(1))
                .columnComment(comment)
                .columnType(column.getColumnType())
                .dataType(column.getDataType())
                .javaType(javaType)
                .javaImport(GenUtils.resolveJavaImport(javaType))
                .tsType(GenUtils.resolveTsType(javaType))
                .nullable(nullable)
                .required(required)
                .pk(false)
                .string(isString)
                .text(text)
                .number(isNumber)
                .date(isDate)
                .dateTime(dateTime)
                .bool(isBoolean)
                .blob(blob)
                .query(query)
                .search(query && isString)
                .build();
    }

    private boolean isTextType(String dataType) {
        return "text".equals(dataType) || "tinytext".equals(dataType)
                || "mediumtext".equals(dataType) || "longtext".equals(dataType);
    }

    private GenCodeDTO renderFile(String templateName, String filePath, String fileType, Map<String, Object> model) {
        GenCodeDTO dto = new GenCodeDTO();
        dto.setFilePath(filePath);
        dto.setFileName(filePath.substring(filePath.lastIndexOf('/') + 1));
        dto.setFileType(fileType);
        dto.setContent(templateEngine.render(templateName, model));
        return dto;
    }

    @Getter
    @Builder
    public static class ColumnModel {
        private String columnName;
        private String propertyName;
        private String propertyUpper;
        private String columnComment;
        private String columnType;
        private String dataType;
        private String javaType;
        private String javaImport;
        private String tsType;
        private boolean nullable;
        private boolean required;
        private boolean pk;
        private boolean string;
        private boolean text;
        private boolean number;
        private boolean date;
        private boolean dateTime;
        private boolean bool;
        private boolean blob;
        private boolean query;
        private boolean search;
    }
}
