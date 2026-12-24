package com.emode.common.model;

import com.emode.common.enums.str.YesOrNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * @author zhl
 * @create 2024/7/17 15:53
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginModel {

    @Schema(title = "token")
    private String token;

    @Schema(title = "是否仍在使用初始密码（仅提示修改）")
    private YesOrNo passwordChangeRequired;

}
