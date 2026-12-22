package com.emode.biz.gen;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.gen.mapperstruct.GenTableStructMapper;
import com.emode.gen.model.dto.GenConfigDTO;
import com.emode.gen.model.query.GenTableQuery;
import com.emode.gen.model.request.GenConfigRequest;
import com.emode.gen.model.vo.GenColumnVo;
import com.emode.gen.model.vo.GenPreviewVo;
import com.emode.gen.model.vo.GenTableVo;
import com.emode.gen.service.IGenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 代码生成业务编排
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SysGenBiz {

    private final IGenService genService;

    /**
     * 数据库表分页
     */
    public IPage<GenTableVo> tablePage(GenTableQuery query) {
        return genService.selectTablePage(query).convert(GenTableStructMapper.INSTANCE::tableDto2Vo);
    }

    /**
     * 表字段列表
     */
    public List<GenColumnVo> columnList(String tableName) {
        return GenTableStructMapper.INSTANCE.columnDtoList2VoList(genService.selectColumns(tableName));
    }

    /**
     * 预览生成代码
     */
    public List<GenPreviewVo> preview(GenConfigRequest request) {
        GenConfigDTO config = GenTableStructMapper.INSTANCE.request2Dto(request);
        return GenTableStructMapper.INSTANCE.codeDtoList2VoList(genService.preview(config));
    }

    /**
     * 生成代码压缩包
     */
    public byte[] download(GenConfigRequest request) {
        GenConfigDTO config = GenTableStructMapper.INSTANCE.request2Dto(request);
        return genService.download(config);
    }
}
