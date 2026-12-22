package com.mini.pojo.model.vo.pc;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/5/16 14:07
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjHomeWorkSubmitCountVo {

    @Schema(title = "需提交总数")
    private Long submitCountSum;

    @Schema(title = "成功总数")
    private Long acCountSum;

    @Schema(title = "矢量图数据")
    private List<XYData> xyDataList;

    @Data
    @EqualsAndHashCode(callSuper = false)
    public static class XYData {
        private String xData;
        private String y1Data;
        private String y2Data;
    }

}
