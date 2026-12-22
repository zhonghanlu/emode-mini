package com.mini.pojo.entity.pc;

import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/4/21 10:31
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjPLabel {

    @Schema(title = "主键 id")
    @TableId
    private Long id;

    @Schema(title = "问题id")
    private Long problemId;

    @Schema(title = "标签id")
    private Long labelId;

}
