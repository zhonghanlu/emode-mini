package com.mini.biz.manager;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.DayWeekMonth;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.date.DateUtil;
import com.mini.manager.service.*;
import com.mini.pc.service.BmOjTestPaperService;
import com.mini.pojo.model.dto.operate.BmCourseBuyDTO;
import com.mini.pojo.model.dto.org.BmTeacherDTO;
import com.mini.pojo.model.query.operate.BmHomeBuyPageQuery;
import com.mini.pojo.model.vo.operate.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2025/7/30 15:26
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmHomePageBiz {

    private final BmStuClassHourService bmStuClassHourService;

    private final BmOrderService bmOrderService;

    private final BmStudentService bmStudentService;

    private final BmOjTestPaperService bmOjTestPaperService;

    private final BmTeacherService bmTeacherService;

    private final BmCourseService bmCourseService;

    /**
     * 首页-数量统计
     */
    public BmHomeCountVo homeCount() {
        // 总计课时，消耗课时
        BmHomeCountVo homeCountVo = bmStuClassHourService.classHourCount();

        // 成交额
        Integer dealAmount = bmOrderService.selectDealAmount();

        // 学生数量
        Integer studentCount = bmStudentService.selectStuCount();

        // 作业数量
        Integer workCount = bmOjTestPaperService.selectWorkCount();

        homeCountVo.setDealAmount(dealAmount);
        homeCountVo.setStudentCount(studentCount);
        homeCountVo.setWorkCount(workCount);
        return homeCountVo;
    }

    /**
     * 购买折线图
     */
    public List<BmCourseBuyVo> homeBuy(BmHomeBuyPageQuery query) {
        List<BmCourseBuyVo> bmCourseBuyVoList = new ArrayList<>();
        // 待整理数据
        List<BmCourseBuyDTO> bmCourseBuyDTOList = bmOrderService.selectBuyDataForDay(query.getStartTime(), query.getEndTime());

        LocalDateTime startTime = query.getStartTime();
        LocalDateTime endTime = query.getEndTime();
        DayWeekMonth dayWeekMonth = query.getDayWeekMonth();

        // 排除周统计
        if (DayWeekMonth.WEEK.equals(dayWeekMonth)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "暂不支持周统计");
        }

        List<Map<String, LocalDate>> betweenDateList = DateUtil.getBetweenDateList(startTime, endTime, query.getDayWeekMonth());

        CourseType[] courseTypes = CourseType.values();

        // 封装数据
        betweenDateList.forEach(betweenDate -> {
            LocalDate localStartTime = betweenDate.get(DateUtil.START);
            LocalDate localEndTime = betweenDate.get(DateUtil.END);

            // 每个课程类型全部统计
            for (CourseType courseType : courseTypes) {
                BmCourseBuyVo bmCourseBuyVo = new BmCourseBuyVo();
                bmCourseBuyVo.setXData(localStartTime.toString());
                bmCourseBuyVo.setCourseType(courseType);

                // 根据总数据，塞入对应课程类型数据
                List<BmCourseBuyDTO> courseBuyDTOList = bmCourseBuyDTOList.stream()
                        .filter(item -> {
                            LocalDate localDate = item.getCreateTime().toLocalDate();
                            return !localDate.isBefore(localStartTime) && !localDate.isAfter(localEndTime);
                        })
                        .filter(item -> item.getCourseType().equals(courseType))
                        .collect(Collectors.toList());

                // 当前时间段，此课程对应的购买量
                int sumBuy = courseBuyDTOList.stream().mapToInt(BmCourseBuyDTO::getBuyCount).sum();
                bmCourseBuyVo.setYData(sumBuy);

                bmCourseBuyVoList.add(bmCourseBuyVo);
            }
        });
        return bmCourseBuyVoList;
    }

    /**
     * 学生占比饼图
     */
    public List<BmCourseStudentVo> homeProportion() {
        return bmStudentService.selectProportion();
    }


    /**
     * 最近课程-最近作业
     */
    public BmHomeCourseWorkVo homeCourseWork() {
        BmTeacherDTO currentTeacher = bmTeacherService.getCurrentTeacherMaybeNull();

        Long teacherId = null;
        if (Objects.nonNull(currentTeacher)) {
            // 查所有
            teacherId = currentTeacher.getId();
        }

        // 最近十节课
        List<BmCourseHomeVo> courseDTOList = bmCourseService.selectByTeacherId(teacherId);

        // 最近布置的十次作业
        List<BmOjHomeworkHomeVo> bmOjTestPaperDTOList = bmOjTestPaperService.selectByTeacherId(teacherId);

        return BmHomeCourseWorkVo.builder()
                .courseVoList(courseDTOList)
                .ojHomeworkVoList(bmOjTestPaperDTOList)
                .build();
    }
}
