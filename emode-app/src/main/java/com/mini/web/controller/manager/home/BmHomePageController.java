package com.mini.web.controller.manager.home;

import com.mini.biz.manager.BmHomePageBiz;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.query.operate.BmHomeBuyPageQuery;
import com.mini.pojo.model.vo.operate.BmCourseBuyVo;
import com.mini.pojo.model.vo.operate.BmCourseStudentVo;
import com.mini.pojo.model.vo.operate.BmHomeCountVo;
import com.mini.pojo.model.vo.operate.BmHomeCourseWorkVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zhl
 * @create 2025/7/30 15:25
 * @description 首页控制器
 */
@Tag(name = "首页", description = "首页")
@Slf4j
@Validated
@RestController
@RequestMapping("/bm-home")
@RequiredArgsConstructor
public class BmHomePageController {

    private final BmHomePageBiz bmHomePageBiz;

    @Operation(summary = "首页-数量统计")
    @GetMapping("/count")
    public Restful<BmHomeCountVo> homeCount() {
        return Restful.OBJECT(bmHomePageBiz.homeCount()).build();
    }

    @Operation(summary = "首页-购买折线图")
    @GetMapping("/buy")
    public Restful<List<BmCourseBuyVo>> homeBuy(@ParameterObject BmHomeBuyPageQuery query) {
        return Restful.OBJECT(bmHomePageBiz.homeBuy(query)).build();
    }

    @Operation(summary = "首页-学生占比饼图")
    @GetMapping("/proportion")
    public Restful<List<BmCourseStudentVo>> homeProportion() {
        return Restful.OBJECT(bmHomePageBiz.homeProportion()).build();
    }

    @Operation(summary = "首页-最近课程-最近作业")
    @GetMapping("/course-work")
    public Restful<BmHomeCourseWorkVo> homeCourseWork() {
        return Restful.OBJECT(bmHomePageBiz.homeCourseWork()).build();
    }

}
