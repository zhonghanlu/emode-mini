package com.mini.biz.pc;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.manager.service.BmCourseService;
import com.mini.pc.service.BmOjCourseStuPaperService;
import com.mini.pc.service.BmOjSubmitService;
import com.mini.pojo.model.dto.pc.BmSubmitPerformanceDTO;
import com.mini.pojo.model.query.pc.BmOjHomeworkBackQuery;
import com.mini.pojo.model.vo.course.BmStuCourseVo;
import com.mini.pojo.model.vo.pc.BmOjHomeworkPerformanceVo;
import com.mini.pojo.model.vo.pc.BmOjHomeworkVo;
import com.mini.pojo.model.vo.pc.BmOjOptFinishVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2025/6/18 14:18
 */
@Component
@RequiredArgsConstructor
public class BmOjHomeworkBiz {

    private final BmOjCourseStuPaperService bmOjCourseStuPaperService;

    private final BmCourseService bmCourseService;

    private final BmOjSubmitService bmOjSubmitService;

    /**
     * 分页
     */
    public IPage<BmOjHomeworkVo> homeworkPage(BmOjHomeworkBackQuery query) {
        return bmOjCourseStuPaperService.selectPage(query);
    }

    /**
     * 作业完成情况
     */
    public List<BmOjHomeworkPerformanceVo> homeworkPerformance(Long courseId, Long paperId) {
        List<BmOjHomeworkPerformanceVo> bmOjHomeworkPerformanceVoList = new ArrayList<>();

        // 1.获取当前课程所有的学生
        List<BmStuCourseVo> bmStuCourseVoList = bmCourseService.courseStuInfo(courseId);

        // 2.获取学生对应此试卷的唯一id  需要进行分组，把stuId进行去重
        Set<Long> stuIdList = bmStuCourseVoList.stream()
                .map(BmStuCourseVo::getStuId)
                .collect(Collectors.toSet());
        // value是此学生在web端的核心关联id
        Map<Long, Long> stuPaperOnlyIdForMap = bmOjCourseStuPaperService.selectByCourseIdAndStuIdAndPaperId(courseId, paperId, stuIdList);

        // 获取唯一idList
        List<Long> onlyRelationIdList = new ArrayList<>(stuPaperOnlyIdForMap.values());

        if (CollectionUtils.isEmpty(onlyRelationIdList)) {
            return bmOjHomeworkPerformanceVoList;
        }

        // 3.通过唯一id获取 每道题的最后一次提交记录
        List<BmSubmitPerformanceDTO> bmSubmitPerformanceDTOList = bmOjSubmitService.selectByOnlyRelationId(onlyRelationIdList);
        // 单题排名
        Map<Long, List<BmSubmitPerformanceDTO>> problemMap = bmSubmitPerformanceDTOList.stream()
                .filter(o -> Objects.nonNull(o.getProblemId()))
                .collect(Collectors.groupingBy(BmSubmitPerformanceDTO::getProblemId));
        problemMap.forEach((key, value) -> {
            value.sort((o1, o2) -> {
                // 首先按分数降序比较
                int scoreCompare = o2.getSingleScore().compareTo(o1.getSingleScore());
                if (scoreCompare != 0) {
                    return scoreCompare;
                }
                // 分数相同时按时间降序比较
                return o1.getOptTime().compareTo(o2.getOptTime());
            });
            for (int i = 0; i < value.size(); i++) {
                BmSubmitPerformanceDTO bmSubmitPerformanceDTO = value.get(i);
                bmSubmitPerformanceDTO.setSingleRanking(i + 1);
            }
        });

        // 根据学生id进行分组
        Map<Long, List<BmSubmitPerformanceDTO>> stuIdMap = bmSubmitPerformanceDTOList.stream().
                collect(Collectors.groupingBy(BmSubmitPerformanceDTO::getStuId));

        // 5.封装学生数据
        bmStuCourseVoList.forEach(bmStuCourseVo -> {
            Long stuId = bmStuCourseVo.getStuId();
            BmOjHomeworkPerformanceVo bmOjHomeworkPerformanceVo = new BmOjHomeworkPerformanceVo();
            bmOjHomeworkPerformanceVo.setStudentId(stuId);
            bmOjHomeworkPerformanceVo.setStudentName(bmStuCourseVo.getStuName());

            // 此学生对应的试卷完成问题详情
            List<BmSubmitPerformanceDTO> bmSubmitPerformanceDTOList1 = stuIdMap.get(stuId);
            if (CollectionUtils.isNotEmpty(bmSubmitPerformanceDTOList1)) {
                // 封装学生所有题目的操作数据
                List<BmOjOptFinishVo> bmOjOptFinishVoList = getBmOjOptFinishVoList(bmSubmitPerformanceDTOList1);

                // 总分
                double sum = bmSubmitPerformanceDTOList1.stream().mapToDouble(BmSubmitPerformanceDTO::getSingleScore).sum();
                // 总耗时
                long optTotalTime = bmSubmitPerformanceDTOList1.stream().mapToLong(BmSubmitPerformanceDTO::getOptTime).sum();
                // 总解决数量
                long solveNum = bmSubmitPerformanceDTOList1.stream().filter(o -> Objects.equals(o.getStatus(), "yes")).count();

                bmOjHomeworkPerformanceVo.setRanking(0);
                bmOjHomeworkPerformanceVo.setSolve(solveNum);
                bmOjHomeworkPerformanceVo.setTotalScore(sum);
                bmOjHomeworkPerformanceVo.setOptTotalTime(optTotalTime);

                bmOjHomeworkPerformanceVo.setBmOjOptFinishVoList(bmOjOptFinishVoList);

                bmOjHomeworkPerformanceVoList.add(bmOjHomeworkPerformanceVo);
            }
        });

        // 根据总分进行排序
        bmOjHomeworkPerformanceVoList.sort(
                (o1, o2) -> {
                    // 首先按分数降序比较
                    int scoreCompare = o2.getTotalScore().compareTo(o1.getTotalScore());
                    if (scoreCompare != 0) {
                        return scoreCompare;
                    }
                    // 分数相同时按时间降序比较
                    return o1.getOptTotalTime().compareTo(o2.getOptTotalTime());
                }
        );
        for (int i = 0; i < bmOjHomeworkPerformanceVoList.size(); i++) {
            bmOjHomeworkPerformanceVoList.get(i).setRanking(i + 1);
        }
        return bmOjHomeworkPerformanceVoList;
    }

    /**
     * 获取学生操作数据
     */
    @NotNull
    private static List<BmOjOptFinishVo> getBmOjOptFinishVoList(List<BmSubmitPerformanceDTO> bmSubmitPerformanceDTOList1) {
        List<BmOjOptFinishVo> bmOjOptFinishVoList = new ArrayList<>();
        bmSubmitPerformanceDTOList1.forEach(bmSubmitPerformanceDTO -> {
            BmOjOptFinishVo bmOjOptFinishVo = new BmOjOptFinishVo();
            bmOjOptFinishVo.setProblemNo(bmSubmitPerformanceDTO.getProblemNo());
            bmOjOptFinishVo.setOptTime(bmSubmitPerformanceDTO.getOptTime());
            bmOjOptFinishVo.setProblemType(bmSubmitPerformanceDTO.getProblemType());
            bmOjOptFinishVo.setStatus(bmSubmitPerformanceDTO.getStatus());
            bmOjOptFinishVo.setSingleScore(bmSubmitPerformanceDTO.getSingleScore());
            bmOjOptFinishVo.setSingleRanking(bmSubmitPerformanceDTO.getSingleRanking());
            bmOjOptFinishVoList.add(bmOjOptFinishVo);
        });
        return bmOjOptFinishVoList;
    }
}
