package com.emode.gen.service.impl;

import com.emode.common.exception.service.EModeServiceException;
import com.emode.gen.engine.GenCodeBuilder;
import com.emode.gen.engine.GenTemplateEngine;
import com.emode.gen.mapper.GenTableMapper;
import com.emode.gen.model.dto.GenCodeDTO;
import com.emode.gen.model.dto.GenColumnDTO;
import com.emode.gen.model.dto.GenConfigDTO;
import com.emode.gen.model.dto.GenTableDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.StreamUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * 代码生成服务测试：配置校验、模板渲染与压缩包下载
 */
@ExtendWith(MockitoExtension.class)
class GenServiceImplTest {

    private static final String TABLE_NAME = "ex_demo_item";

    private static final String ENTITY_PATH =
            "backend/src/main/java/com/emode/example/demoItem/entity/DemoItem.java";

    @Mock
    private GenTableMapper genTableMapper;

    private GenServiceImpl genService;

    @BeforeEach
    void setUp() {
        genService = new GenServiceImpl(genTableMapper,
                new GenCodeBuilder(new GenTemplateEngine()));
    }

    @Test
    @DisplayName("预览代码补齐默认配置并生成完整前后端文件")
    void previewShouldGenerateCodeFiles() {
        stubTableMeta();

        List<GenCodeDTO> files = genService.preview(baseConfig());

        assertThat(files).hasSize(16);
        GenCodeDTO entityFile = findFile(files, ENTITY_PATH);
        assertThat(entityFile.getFileName()).isEqualTo("DemoItem.java");
        assertThat(entityFile.getFileType()).isEqualTo("java");
        assertThat(entityFile.getContent())
                .contains("package com.emode.example.demoItem.entity;")
                .contains("@TableName(\"ex_demo_item\")")
                .contains("public class DemoItem extends CommonEntity")
                .contains("private String name;")
                .contains("private Integer sort;")
                .doesNotContain("delFlag");
        GenCodeDTO controllerFile = findFile(files,
                "backend/src/main/java/com/emode/web/controller/example/DemoItemController.java");
        assertThat(controllerFile.getContent())
                .contains("@RequestMapping(\"/example/demo-item\")")
                .contains("@SaCheckPermission(\"example:demoItem:add\")");
        assertThat(files).extracting(GenCodeDTO::getFilePath)
                .contains("backend/src/main/java/com/emode/biz/example/DemoItemBiz.java",
                        "backend/src/main/java/com/emode/example/demoItem/service/IDemoItemService.java",
                        "frontend/src/api/example/demoItem/demoItem.ts",
                        "frontend/src/api/example/demoItem/demoItem.d.ts",
                        "frontend/src/views/example/demoItem/index.vue",
                        "frontend/src/views/example/demoItem/AddOrUpdate.vue");
    }

    @Test
    @DisplayName("下载代码返回包含全部生成文件的 zip 压缩包")
    void downloadShouldReturnZipWithAllFiles() throws IOException {
        stubTableMeta();

        byte[] zipBytes = genService.download(baseConfig());

        Map<String, String> entries = readZipEntries(zipBytes);
        assertThat(entries).hasSize(16);
        assertThat(entries).containsKey(ENTITY_PATH);
        assertThat(entries.get(ENTITY_PATH)).contains("public class DemoItem extends CommonEntity");
        assertThat(entries).containsKey("frontend/src/views/example/demoItem/index.vue");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidConfigs")
    @DisplayName("非法生成配置被拒绝")
    void previewShouldRejectInvalidConfig(String expectedMessage, Consumer<GenConfigDTO> customizer) {
        GenConfigDTO config = baseConfig();
        customizer.accept(config);

        assertThatThrownBy(() -> genService.preview(config))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    @DisplayName("表不存在时预览失败")
    void previewShouldRejectMissingTable() {
        when(genTableMapper.selectTable(TABLE_NAME)).thenReturn(null);

        assertThatThrownBy(() -> genService.preview(baseConfig()))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("表不存在：" + TABLE_NAME);
    }

    @Test
    @DisplayName("表字段为空时预览失败")
    void previewShouldRejectEmptyColumns() {
        when(genTableMapper.selectTable(TABLE_NAME)).thenReturn(buildTable());
        when(genTableMapper.selectColumns(TABLE_NAME)).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> genService.preview(baseConfig()))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("表字段不存在：" + TABLE_NAME);
    }

    @Test
    @DisplayName("表缺少主键时预览失败")
    void previewShouldRejectTableWithoutPrimaryKey() {
        GenColumnDTO nameColumn = buildColumn("name", "varchar", "varchar(100)", null);
        when(genTableMapper.selectTable(TABLE_NAME)).thenReturn(buildTable());
        when(genTableMapper.selectColumns(TABLE_NAME)).thenReturn(Collections.singletonList(nameColumn));

        assertThatThrownBy(() -> genService.preview(baseConfig()))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("表缺少主键：" + TABLE_NAME);
    }

    @Test
    @DisplayName("查询字段时表名不可为空")
    void selectColumnsShouldRejectBlankTableName() {
        assertThatThrownBy(() -> genService.selectColumns(" "))
                .isInstanceOf(EModeServiceException.class)
                .hasMessage("表名不可为空");
    }

    private static Stream<Arguments> invalidConfigs() {
        return Stream.of(
                Arguments.of("表名不可为空", (Consumer<GenConfigDTO>) config -> config.setTableName(" ")),
                Arguments.of("模块名格式有误", (Consumer<GenConfigDTO>) config -> config.setModuleName("bad-name")),
                Arguments.of("业务名格式有误", (Consumer<GenConfigDTO>) config -> config.setBusinessName("bad name")),
                Arguments.of("类名格式有误", (Consumer<GenConfigDTO>) config -> config.setClassName("1Demo")),
                Arguments.of("包名格式有误", (Consumer<GenConfigDTO>) config -> config.setPackageName("com.emode.bad-package")),
                Arguments.of("权限前缀格式有误", (Consumer<GenConfigDTO>) config -> config.setPermissionPrefix("bad prefix")),
                Arguments.of("接口路径格式有误", (Consumer<GenConfigDTO>) config -> config.setApiPath("/bad path"))
        );
    }

    private GenConfigDTO baseConfig() {
        GenConfigDTO config = new GenConfigDTO();
        config.setTableName(TABLE_NAME);
        config.setModuleName("example");
        config.setBusinessName("demoItem");
        return config;
    }

    private void stubTableMeta() {
        when(genTableMapper.selectTable(TABLE_NAME)).thenReturn(buildTable());
        when(genTableMapper.selectColumns(TABLE_NAME)).thenReturn(buildColumns());
    }

    private GenTableDTO buildTable() {
        GenTableDTO table = new GenTableDTO();
        table.setTableName(TABLE_NAME);
        table.setTableComment("示例表");
        table.setEngine("InnoDB");
        return table;
    }

    private List<GenColumnDTO> buildColumns() {
        GenColumnDTO idColumn = buildColumn("id", "bigint", "bigint", "PRI");
        idColumn.setIsNullable("NO");
        idColumn.setExtra("auto_increment");
        idColumn.setColumnComment("主键id");
        GenColumnDTO nameColumn = buildColumn("name", "varchar", "varchar(100)", null);
        nameColumn.setColumnComment("名称");
        GenColumnDTO statusColumn = buildColumn("status", "varchar", "varchar(10)", null);
        statusColumn.setColumnComment("状态");
        GenColumnDTO sortColumn = buildColumn("sort", "int", "int", null);
        sortColumn.setColumnDefault("0");
        sortColumn.setColumnComment("排序");
        return Arrays.asList(
                idColumn,
                nameColumn,
                statusColumn,
                sortColumn,
                buildColumn("create_time", "datetime", "datetime", null),
                buildColumn("del_flag", "tinyint", "tinyint(1)", null));
    }

    private GenColumnDTO buildColumn(String columnName, String dataType, String columnType, String columnKey) {
        GenColumnDTO column = new GenColumnDTO();
        column.setColumnName(columnName);
        column.setDataType(dataType);
        column.setColumnType(columnType);
        column.setColumnKey(columnKey);
        column.setIsNullable("YES");
        return column;
    }

    private GenCodeDTO findFile(List<GenCodeDTO> files, String filePath) {
        return files.stream().filter(file -> filePath.equals(file.getFilePath())).findFirst()
                .orElseThrow(() -> new AssertionError("未生成文件：" + filePath));
    }

    private Map<String, String> readZipEntries(byte[] zipBytes) throws IOException {
        Map<String, String> entries = new LinkedHashMap<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(zipBytes), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                entries.put(entry.getName(), StreamUtils.copyToString(zip, StandardCharsets.UTF_8));
            }
        }
        return entries;
    }
}
