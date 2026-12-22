package com.mini.pojo.model.vo.operate;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/8/11 16:13
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmClassHourReportVo {

    @Schema(title = "总课时数")
    private Integer classHourCountSum;

    @Schema(title = "消耗课时数")
    private Integer classHourCountConsume;

    @Schema(title = "未消耗课时数")
    private Integer classHourCountUnexpensed;

    @Schema(title = "课时报告分页详情")
    private IPage<BmClassHourReportDetailVo> page;
}
