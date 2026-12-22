package com.mini.pojo.model.vo.pc;

import com.mini.common.enums.str.LanguageOj;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author zhl
 * @create 2025/8/26 9:19
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmOjLanguageTemplateVo {

    @Schema(title = "语言类型")
    private LanguageOj language;

    @Schema(title = "语言模版")
    private String template;
}
