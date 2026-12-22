package com.mini.web.controller.pc.back;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.pc.BmOjHomeworkBiz;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.query.pc.BmOjHomeworkBackQuery;
import com.mini.pojo.model.vo.pc.BmOjHomeworkPerformanceVo;
import com.mini.pojo.model.vo.pc.BmOjHomeworkVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zhl
 * @create 2025/6/18 14:16
 */
@Tag(name = "作业管理", description = "作业管理")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/bm-oj-homework-paper")
public class BmOjHomeworkController {

    private final BmOjHomeworkBiz bmOjHomeworkBiz;

    @Operation(summary = "作业列表")
    @GetMapping("/page")
    public Restful<IPage<BmOjHomeworkVo>> homeworkPage(@ParameterObject BmOjHomeworkBackQuery query) {
        return Restful.OBJECT(bmOjHomeworkBiz.homeworkPage(query)).build();
    }

    @Operation(summary = "作业完成情况")
    @GetMapping("/homework-performance/{courseId}/{paperId}")
    public Restful<List<BmOjHomeworkPerformanceVo>> homeworkPerformance(@PathVariable("courseId") Long courseId, @PathVariable("paperId") Long paperId) {
        return Restful.OBJECT(bmOjHomeworkBiz.homeworkPerformance(courseId, paperId)).build();
    }

}
