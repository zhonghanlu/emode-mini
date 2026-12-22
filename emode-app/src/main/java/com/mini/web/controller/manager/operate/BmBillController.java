package com.mini.web.controller.manager.operate;

import com.mini.biz.manager.operate.BmBillBiz;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.query.operate.BmBillQuery;
import com.mini.pojo.model.vo.operate.BmBillVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhl
 * @create 2025/8/11 15:36
 */
@Tag(name = "总账管理", description = "总账管理")
@Slf4j
@Validated
@RestController
@RequestMapping("/bm-bill")
@RequiredArgsConstructor
public class BmBillController {

    private final BmBillBiz bmBillBiz;

    @Operation(summary = "总账数据展示", description = "bmOrderBillVoList.id与bmWxBillVoList.outTradeNo左右列表进行比较，相同默认颜色，不同颜色加重黄色")
    @GetMapping("/display")
    public Restful<BmBillVo> display(@ParameterObject BmBillQuery query) {
        return Restful.OBJECT(bmBillBiz.display(query)).build();
    }

}
