package com.mini.web.controller.pc.web;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.pc.BmOjRankingBiz;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.query.pc.BmOjRankingPaperQuery;
import com.mini.pojo.model.vo.pc.BmOjRankingPaperVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhl
 * @create 2025/6/19 13:47
 */
@Tag(name = "排行榜", description = "排行榜")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-ranking-paper")
public class BmOjRankingController {

    private final BmOjRankingBiz bmOjRankingBiz;

    @Operation(summary = "排行榜")
    @GetMapping("/page")
    public Restful<IPage<BmOjRankingPaperVo>> rankingPaperPage(@ParameterObject BmOjRankingPaperQuery query) {
        return Restful.OBJECT(bmOjRankingBiz.rankingPaperPage(query)).build();
    }

}
