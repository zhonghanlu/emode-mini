package com.mini.web.controller.app.business;

import com.mini.biz.app.business.AppHomeSchoolBiz;
import com.mini.common.annotation.OptLog;
import com.mini.common.utils.webmvc.Restful;
import com.mini.pojo.model.query.business.BmTutorQuery;
import com.mini.pojo.model.request.edu.BmTutorApplyRequest;
import com.mini.pojo.model.request.operate.BmIdeaRequest;
import com.mini.pojo.model.vo.business.BmHandlerClassHourVo;
import com.mini.pojo.model.vo.business.BmPatriarchStuBaseInfo;
import com.mini.pojo.model.vo.edu.BmTutorTeacherVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @author zhl
 * @create 2025/3/18 16:08
 */
@Tag(description = "家校一体", name = "家校一体")
@Slf4j
@Validated
@RestController
@RequestMapping("/app/home-school")
@RequiredArgsConstructor
public class AppHomeSchoolController {

    private final AppHomeSchoolBiz appHomeSchoolBiz;

    @Operation(summary = "我的孩子以及对应课程信息")
    @GetMapping("/get-stu-info")
    public Restful<List<BmPatriarchStuBaseInfo>> myStuInfo() {
        return Restful.OBJECT(appHomeSchoolBiz.getMyStuInfo()).build();
    }

    @Operation(summary = "补课老师列表")
    @GetMapping("/get-tutor-teacher")
    public Restful<List<BmTutorTeacherVo>> tutorTeacherList() {
        return Restful.OBJECT(appHomeSchoolBiz.getTutorTeacherList("", "")).build();
    }

    @OptLog
    @Operation(summary = "选择教师-计算消耗课时")
    @GetMapping("/handler-class-hour")
    public Restful<BmHandlerClassHourVo> handlerClassHour(@ParameterObject @Valid BmTutorQuery query) {
        return Restful.OBJECT(appHomeSchoolBiz.getHandlerClassHour(query)).build();
    }

    @OptLog
    @Operation(summary = "提交预约")
    @PostMapping("/submit-tutor")
    public Restful<Void> submitTutorApply(@RequestBody @Valid BmTutorApplyRequest request) {
        appHomeSchoolBiz.submitTutorApply(request);
        return Restful.SUCCESS().build();
    }

    @OptLog
    @Operation(summary = "提交建议")
    @PostMapping("/submit-idea")
    public Restful<Void> submitIdea(@RequestBody @Valid BmIdeaRequest request) {
        appHomeSchoolBiz.submitIdea(request);
        return Restful.SUCCESS().build();
    }


}
