package com.mini.pojo.model.dto.org;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/12/24 16:50
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmStuSignRateDTO {

    private Long stuId;

    private Double signRate;
}
