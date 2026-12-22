package com.mini.pojo.model.query.pc;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.utils.webmvc.PageQuery;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.ibatis.annotations.Param;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/5/20 14:31
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BmOjHomeworkQuery extends PageQuery {

    @Parameter(description = "试卷名称")
    private String testPaperName;

    @Parameter(description = "是否完成")
    private YesOrNo yesOrNo;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Parameter(description = "开始时间")
    private LocalDateTime startTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Parameter(description = "结束时间")
    private LocalDateTime endTime;

}
