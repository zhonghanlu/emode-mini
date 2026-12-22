package com.mini.pojo.model.vo.pc;

import com.mini.common.enums.str.SubmitStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author zhl
 * @create 2025/5/9 15:06
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOJSubmitOperateVo {

    @Schema(description = "提交状态")
    private SubmitStatus status;

    @Schema(description = "提交唯一id")
    private String uniqueId;

    @Schema(description = "分数")
    private Integer score;

    @Schema(description = "输入样例")
    private List<String> inputCaseList;

    @Schema(description = "输出样例")
    private List<String> outputCaseList;

    @Schema(description = "错误信息")
    private String errorMsg;

}
