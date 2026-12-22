package com.mini.pojo.model.request.course;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Author : zhl
 * @Date: 2025/6/24 21:05
 * @Description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BmConfirmedRequest {

   @NotNull(message = "待分班信息不可为空")
   @Schema(title = "待分班信息")
   private List<BmPlacementConfirmedClassRequest> bmPlacementConfirmedClassRequests;

}
