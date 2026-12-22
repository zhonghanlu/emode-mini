package com.mini.pojo.model.request.org;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhl
 * @create 2025/6/17 9:45
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmStudentOjRequest {

    @NotNull(message = "学生id列表不可为空")
    @Schema(title = "学生id列表")
    private List<Long> stuIdList;

}
