package com.mini.biz.pc;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.pc.service.BmOjSubmitService;
import com.mini.pojo.model.query.pc.BmOjRankingPaperQuery;
import com.mini.pojo.model.vo.pc.BmOjRankingPaperVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author zhl
 * @create 2025/6/19 13:49
 */
@Component
@RequiredArgsConstructor
public class BmOjRankingBiz {

    private final BmOjSubmitService bmOjSubmitService;

    /**
     * 排行榜
     */
    public IPage<BmOjRankingPaperVo> rankingPaperPage(BmOjRankingPaperQuery query) {
        return bmOjSubmitService.rankingPage(query);
    }
}
