package com.mini.biz.pc;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.base.service.ISysConfigService;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.str.ProblemType;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.LoginUtils;
import com.mini.pc.service.BmOjOptionSubmitService;
import com.mini.pc.service.BmOjSubmitService;
import com.mini.pojo.model.dto.pc.BmOjOptionSubmitDTO;
import com.mini.pojo.model.dto.pc.BmOjSubmitDTO;
import com.mini.pojo.model.dto.pc.BmOjSubmitPaperDTO;
import com.mini.pojo.model.dto.pc.BmOjSubmitPaperOptionDTO;
import com.mini.pojo.model.query.pc.BmOjSubmitHistoryPaper;
import com.mini.pojo.model.query.pc.BmOjSubmitHistoryQuery;
import com.mini.pojo.model.vo.pc.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2025/6/19 14:49
 */
@Component
@RequiredArgsConstructor
public class BmOjSubmitHistoryBiz {

    private final BmOjSubmitService bmOjSubmitService;

    private final BmOjOptionSubmitService bmOjOptionSubmitService;

    private final BmOjProblemBiz bmOjProblemBiz;

    private final BmOjTestPaperBiz bmOjTestPaperBiz;

    private final ISysConfigService sysConfigService;

    // 教师的 OJ id key
    private static final String TEACHER_OJ_STU_ID = "teacher_oj_stuId";

    /**
     * 提交记录
     */
    public IPage<BmOjSubmitHistoryVo> submitHistoryPage(BmOjSubmitHistoryQuery query) {
        Long studentId = LoginUtils.getLoginUser().getStudentId();
        query.setStuId(studentId);

        // 如果是教师的 OJ 账户默认放开全部的访问权限
        handlerTeacherOJPermission(query, studentId);
        return bmOjSubmitService.submitHistoryPage(query);
    }

    /**
     * 试卷提交记录
     */
    public IPage<BmOjSubmitPaperHistoryVo> submitPaperHistoryPage(BmOjSubmitHistoryQuery query) {
        Long studentId = LoginUtils.getLoginUser().getStudentId();
        query.setStuId(studentId);

        // 如果是教师的 OJ 账户默认放开全部的访问权限
        handlerTeacherOJPermission(query, studentId);
        return bmOjSubmitService.submitPaperHistoryPage(query);
    }

    /**
     *
     * @param query     入参条件
     * @param studentId 当前学生 id
     *                  处理教师的 OJ 账户权限
     */
    private void handlerTeacherOJPermission(BmOjSubmitHistoryQuery query, Long studentId) {
        // 如果是教师的 OJ 账户默认放开全部的访问权限
        String stuIdStr = sysConfigService.searchByKey(TEACHER_OJ_STU_ID);
        if (StringUtils.isNoneBlank(stuIdStr)) {
            List<String> stuIdList = Arrays.asList(stuIdStr.split(","));
            if (stuIdList.contains(String.valueOf(studentId))) {
                query.setStuId(null);
            }
        }
    }

    /**
     * 题目提交记录详情
     */
    public BmOjSubmitHistoryDetailVo detail(Long submitId, Long problemId) {
        BmOjSubmitHistoryDetailVo historyDetailVo = new BmOjSubmitHistoryDetailVo();

        // 问题详情
        BmOjProblemVo bmOjProblemVo = bmOjProblemBiz.detail(problemId);
        historyDetailVo.setBmOjProblemVo(bmOjProblemVo);

        ProblemType problemType = bmOjProblemVo.getProblemType();
        historyDetailVo.setProblemType(problemType);
        // 用户提交详情
        switch (problemType) {
            case S_CHOICE:
            case M_CHOICE:
            case ESTIMATE:
                BmOjOptionSubmitDTO optionSubmitDTO = bmOjOptionSubmitService.selectBySubmitId(submitId);
                String optionInput = optionSubmitDTO.getOptionInput();
                Set<Long> optionList = Arrays.stream(optionInput.split(",")).map(Long::parseLong).collect(Collectors.toSet());
                historyDetailVo.setOptionIdList(optionList);
                break;
            case OPERATION:
                BmOjSubmitDTO bmOjSubmitDTO = bmOjSubmitService.selectById(submitId);
                historyDetailVo.setLanguage(bmOjSubmitDTO.getLanguage());
                historyDetailVo.setSubmitCode(bmOjSubmitDTO.getCodeInput());
                break;
            default:
                throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "不支持的题目类型");
        }
        return historyDetailVo;
    }

    /**
     * 试卷提交记录详情
     */
    public BmOjSubmitHistoryPaperDetailVo paperDetail(BmOjSubmitHistoryPaper query) {
        BmOjSubmitHistoryPaperDetailVo historyPaperDetailVo = new BmOjSubmitHistoryPaperDetailVo();
        Long paperId = query.getPaperId();

        // 试卷详情数据
        BmOjTestPaperDetailVo paperDetailVo = bmOjTestPaperBiz.detail(paperId);
        historyPaperDetailVo.setBmOjTestPaperDetailVo(paperDetailVo);

        // 用户提交答案数据
        List<BmOjSubmitPaperOptionDTO> bmOjSubmitPaperOPtionDTOList = bmOjOptionSubmitService.submitPaperOptionData(query.getOnlyRelationId(), paperId, query.getCreateTime());
        List<BmOjSubmitPaperDTO> bmOjSubmitPaperDTOList = bmOjSubmitService.submitPaperData(query.getOnlyRelationId(), paperId, query.getCreateTime());

        // 封装数据
        historyPaperDetailVo.setBmPaperSubmitContentAnswerList(buildResultData(bmOjSubmitPaperOPtionDTOList, bmOjSubmitPaperDTOList));
        return historyPaperDetailVo;
    }

    /**
     * 构建结果数据
     */
    private static List<BmOjSubmitHistoryPaperDetailVo.BmPaperSubmitContentAnswer> buildResultData(List<BmOjSubmitPaperOptionDTO> bmOjSubmitPaperOPtionDTOList, List<BmOjSubmitPaperDTO> bmOjSubmitPaperDTOList) {
        List<BmOjSubmitHistoryPaperDetailVo.BmPaperSubmitContentAnswer> bmPaperSubmitContentAnswerList = new ArrayList<>();
        bmOjSubmitPaperOPtionDTOList.forEach(item -> {
            BmOjSubmitHistoryPaperDetailVo.BmPaperSubmitContentAnswer submitContentAnswer = new BmOjSubmitHistoryPaperDetailVo.BmPaperSubmitContentAnswer();
            submitContentAnswer.setProblemId(item.getProblemId());
            submitContentAnswer.setProblemType(item.getProblemType());
            submitContentAnswer.setOptionId(item.getOptionIdList());
            submitContentAnswer.setAnswerIdList(item.getAnswerIdList());
            bmPaperSubmitContentAnswerList.add(submitContentAnswer);
        });

        bmOjSubmitPaperDTOList.forEach(item -> {
            BmOjSubmitHistoryPaperDetailVo.BmPaperSubmitContentAnswer submitContentAnswer = new BmOjSubmitHistoryPaperDetailVo.BmPaperSubmitContentAnswer();
            submitContentAnswer.setProblemId(item.getProblemId());
            submitContentAnswer.setProblemType(item.getProblemType());
            submitContentAnswer.setLanguage(item.getLanguage());
            submitContentAnswer.setSubmitCode(item.getSubmitCode());
            bmPaperSubmitContentAnswerList.add(submitContentAnswer);
        });
        return bmPaperSubmitContentAnswerList;
    }
}
