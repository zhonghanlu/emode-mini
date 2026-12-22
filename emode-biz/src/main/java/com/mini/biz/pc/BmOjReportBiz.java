package com.mini.biz.pc;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.str.SubmitStatus;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.model.LoginUser;
import com.mini.common.utils.LoginUtils;
import com.mini.common.utils.date.DateUtil;
import com.mini.pc.service.BmOjCourseStuPaperService;
import com.mini.pc.service.BmOjSubmitService;
import com.mini.pojo.model.dto.pc.BmOjCourseStuPaperDTO;
import com.mini.pojo.model.dto.pc.BmOjSubmitCountDTO;
import com.mini.pojo.model.dto.pc.BmOjSubmitTimeDTO;
import com.mini.pojo.model.query.pc.BmOjHomeWorkSubmitCountQuery;
import com.mini.pojo.model.query.pc.BmOjSubmitCountQuery;
import com.mini.pojo.model.vo.pc.BmOjHomeWorkSubmitCountVo;
import com.mini.pojo.model.vo.pc.BmOjSubmitCountVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2025/5/16 14:03
 */
@Component
@RequiredArgsConstructor
public class BmOjReportBiz {

    private final BmOjSubmitService bmOjSubmitService;

    private final BmOjCourseStuPaperService bmOjCourseStuPaperService;

    /**
     * 提交量 矢量图
     */
    public BmOjSubmitCountVo submitCount(BmOjSubmitCountQuery query) {
        List<BmOjSubmitCountVo.XYData> xyDataList = new ArrayList<>();
        LoginUser loginUser = LoginUtils.getLoginUser();
        Long studentId = loginUser.getStudentId();

        // 期间所有提交数据
        List<BmOjSubmitTimeDTO> bmOjSubmitTimeDTOList = bmOjSubmitService.selectBetweenYearTime(studentId, query);
        // 获取时间map
        List<Map<String, LocalDate>> betweenDateList = DateUtil.getBetweenDateList(query.getYearStartTime(), query.getYearEndTime(), query.getWeekOrMonth());

        betweenDateList.forEach(betweenDate -> {
            LocalDate localStartTime = betweenDate.get(DateUtil.START);
            LocalDate localEndTime = betweenDate.get(DateUtil.END);
            // 获取x轴数据，当前
            String xData;
            switch (query.getWeekOrMonth()) {
                case WEEK:
                    xData = "第" + localStartTime.get(WeekFields.of(Locale.getDefault()).weekOfYear()) + "周";
                    break;
                case MONTH:
                    xData = "第" + localStartTime.getMonthValue() + "月";
                    break;
                default:
                    throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "未知维度入参");
            }
            // 从总数据中过滤
            List<BmOjSubmitTimeDTO> bmOjSubmitTimeDTOList1 = bmOjSubmitTimeDTOList
                    .stream()
                    .filter(bmOjSubmitTimeDTO -> {
                        LocalDate localDate = bmOjSubmitTimeDTO.getSubmitTime().toLocalDate();
                        return !localDate.isBefore(localStartTime) && !localDate.isAfter(localEndTime);
                    }).collect(Collectors.toList());
            BmOjSubmitCountVo.XYData xyData = new BmOjSubmitCountVo.XYData();
            xyData.setXData(xData);
            xyData.setYData(String.valueOf(bmOjSubmitTimeDTOList1.size()));
            xyDataList.add(xyData);
        });

        // AC 量
        long acCount = bmOjSubmitTimeDTOList.stream()
                .filter(item -> item.getStatus().equals(SubmitStatus.STATUS_ACCEPTED.getStringValue()) ||
                        item.getStatus().equals(YesOrNo.YES.getStringValue()))
                .count();

        return BmOjSubmitCountVo.builder()
                .submitCountSum(bmOjSubmitTimeDTOList.size())
                .acCountSum(acCount)
                .xyDataList(xyDataList)
                .build();
    }

    /**
     * 作业提交量 矢量图
     */
    public BmOjHomeWorkSubmitCountVo homeWorkSubmitCount(BmOjHomeWorkSubmitCountQuery query) {
        BmOjHomeWorkSubmitCountVo bmOjHomeWorkSubmitCountVo = new BmOjHomeWorkSubmitCountVo();
        List<BmOjHomeWorkSubmitCountVo.XYData> xyDataList = new ArrayList<>();

        LoginUser loginUser = LoginUtils.getLoginUser();
        Long studentId = loginUser.getStudentId();
        // 根据时间查出此时间段的所有作业
        List<BmOjCourseStuPaperDTO> bmOjCourseStuPaperDTOList = bmOjCourseStuPaperService.
                selectByStudentIdAndTime(studentId, query.getYearStartTime(), query.getYearEndTime());
        // 根据时间查出此时间段的所有作业提交量
        List<BmOjSubmitCountDTO> bmOjSubmitCountDTOList = bmOjSubmitService
                .selectBetweenYearCount(studentId, query.getYearStartTime(), query.getYearEndTime());

        // 获取时间段
        List<Map<String, LocalDate>> betweenDateList = DateUtil.getBetweenDateList(query.getYearStartTime(), query.getYearEndTime(), query.getWeekOrMonth());

        // 筛选数据
        betweenDateList.forEach(betweenDate -> {
            LocalDate localStartTime = betweenDate.get(DateUtil.START);
            LocalDate localEndTime = betweenDate.get(DateUtil.END);
            // 获取x轴数据，当前
            String xData;
            switch (query.getWeekOrMonth()) {
                case WEEK:
                    xData = "第" + localStartTime.get(WeekFields.of(Locale.getDefault()).weekOfYear()) + "周";
                    break;
                case MONTH:
                    xData = "第" + localStartTime.getMonthValue() + "月";
                    break;
                default:
                    throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "未知维度入参");
            }
            // 从总数据中过滤
            List<BmOjCourseStuPaperDTO> bmOjCourseStuPaperDTOList1 = bmOjCourseStuPaperDTOList.stream().filter(bmOJCourseStuPaperDTO -> {
                LocalDate localDate = bmOJCourseStuPaperDTO.getCreateTime().toLocalDate();
                return !localDate.isBefore(localStartTime) && !localDate.isAfter(localEndTime);
            }).collect(Collectors.toList());

            List<BmOjSubmitCountDTO> bmOjSubmitCountDTOList1 = bmOjSubmitCountDTOList.stream().filter(bmOjSubmitCountDTO -> {
                LocalDate localDate = bmOjSubmitCountDTO.getSubmitTime().toLocalDate();
                return !localDate.isBefore(localStartTime) && !localDate.isAfter(localEndTime);
            }).collect(Collectors.toList());

            // 封装
            BmOjHomeWorkSubmitCountVo.XYData xyData = new BmOjHomeWorkSubmitCountVo.XYData();
            xyData.setXData(xData);
            long sum = bmOjCourseStuPaperDTOList1.stream().mapToLong(BmOjCourseStuPaperDTO::getProblemNum).sum();
            xyData.setY1Data(String.valueOf(sum));
            long sum1 = bmOjSubmitCountDTOList1.stream().mapToLong(BmOjSubmitCountDTO::getSubmitCount).sum();
            xyData.setY2Data(String.valueOf(sum1));
            xyDataList.add(xyData);
        });

        // 需提交总数
        long sum = bmOjCourseStuPaperDTOList.stream().mapToLong(BmOjCourseStuPaperDTO::getProblemNum).sum();
        bmOjHomeWorkSubmitCountVo.setSubmitCountSum(sum);

        // ac总数 每道题仅算一次ac
        long acSum = bmOjSubmitCountDTOList.stream().mapToLong(BmOjSubmitCountDTO::getSubmitCount).sum();
        bmOjHomeWorkSubmitCountVo.setAcCountSum(acSum);

        bmOjHomeWorkSubmitCountVo.setXyDataList(xyDataList);
        return bmOjHomeWorkSubmitCountVo;
    }
}
