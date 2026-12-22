package com.emode.example.demo.model.dto;

import com.emode.common.enums.str.YesOrNo;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * CRUD 模板示例 DTO
 */
@Data
public class DemoItemDTO {

    private Long id;

    private String name;

    private String code;

    private YesOrNo status;

    private Integer sort;

    private String remark;

    private LocalDateTime createTime;
}
