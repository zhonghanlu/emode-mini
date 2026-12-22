package com.mini.pojo.model.query.pc;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @author zhl
 * @create 2025/9/11 17:30
 */
@Data
@EqualsAndHashCode
public class BmOjSubmitHistoryPaper {

    @NotNull(message = "唯一关联id不能为空")
    @Schema(title = "唯一关联id")
    private Long onlyRelationId;

    @NotNull(message = "试卷id不能为空")
    @Schema(title = "试卷id")
    private Long paperId;

    @NotNull(message = "提交时间不能为空")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(title = "提交时间")
    private LocalDateTime createTime;

}
