package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/5/16 14:03
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class BmOjSubmitCountVo {

    @Schema(title = "提交总数")
    private int submitCountSum;

    @Schema(title = "成果总数")
    private Long acCountSum;

    @Schema(title = "矢量图数据")
    private List<XYData> xyDataList;

    @Data
    @EqualsAndHashCode(callSuper = false)
    public static class XYData {
        private String xData;
        private String yData;
    }

}
