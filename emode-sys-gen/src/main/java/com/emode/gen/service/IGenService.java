package com.emode.gen.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.gen.model.dto.GenCodeDTO;
import com.emode.gen.model.dto.GenColumnDTO;
import com.emode.gen.model.dto.GenConfigDTO;
import com.emode.gen.model.dto.GenTableDTO;
import com.emode.gen.model.query.GenTableQuery;

import java.util.List;

/**
 * 代码生成服务接口
 */
public interface IGenService {

    /**
     * 数据库表分页
     */
    IPage<GenTableDTO> selectTablePage(GenTableQuery query);

    /**
     * 表字段列表
     */
    List<GenColumnDTO> selectColumns(String tableName);

    /**
     * 预览生成代码
     */
    List<GenCodeDTO> preview(GenConfigDTO config);

    /**
     * 生成 zip 压缩包
     */
    byte[] download(GenConfigDTO config);
}
