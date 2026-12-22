package com.mini.biz.oj;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.RedisConstant;
import com.mini.common.enums.str.SubmitStatus;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.DecimalUtil;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.oj.judge.param.JudgeContext;
import com.mini.pc.service.BmOjCaseService;
import com.mini.pc.service.BmOjProblemService;
import com.mini.pc.service.BmOjSubmitService;
import com.mini.pojo.model.dto.pc.BmOjCaseDTO;
import com.mini.pojo.model.dto.pc.BmOjProblemDTO;
import com.mini.pojo.model.dto.pc.BmOjSubmitDTO;
import com.mini.pojo.model.vo.pc.BmOJSubmitOperateVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2025/12/31 10:29
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmOjExecService {

    private final GoJudgeRun goJudgeRun;

    private final BmOjProblemService bmOjProblemService;

    private final BmOjCaseService bmOjCaseService;

    private final BmOjSubmitService bmOjSubmitService;


    /**
     * 运行
     *
     * @param judgeContext 判题参数
     *                     <p>
     *                     核心任务处理case的判断处理
     */
    public void run(JudgeContext judgeContext) {
        String redisKey = RedisConstant.OJ_JUDGE_PROBLEM_DETAIL + judgeContext.getUniqueId();
        Long problemId = judgeContext.getProblemId();
        // 1.调用判题机进行判题
        List<String> outCaseList = null;
        try {
            outCaseList = goJudgeRun.run(judgeContext);
        } catch (Exception e) {
            handlerSyncError(redisKey, e.getMessage());
            return;
        }

        // 2.进行case比对
        // 校验题目
        BmOjProblemDTO bmOjProblemDTO = bmOjProblemService.selectById(problemId);

        // 校验测试用例是否充分
        List<BmOjCaseDTO> bmOjCaseDTOList = bmOjCaseService.selectByProblemIdForDto(problemId);
        if (CollectionUtils.isEmpty(bmOjCaseDTOList)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "操作题，测试用例不足");
        }

        // 根据返回结果进行计分
        int successSize = 0;
        int caseSize = bmOjCaseDTOList.size();
        if (caseSize != outCaseList.size()) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "题目运行不充分，测试用例未执行完全");
        }
        // 结果比较
        for (int i = 0; i < bmOjCaseDTOList.size(); i++) {
            if (bmOjCaseDTOList.get(i).getOutputCase().equals(outCaseList.get(i))) {
                successSize++;
            }
        }

        // 计算成功率
        double successRate = DecimalUtil.div(successSize, caseSize, 2);
        // 题目分数
        Integer problemScore = bmOjProblemDTO.getProblemScore();
        // 最终分数 四舍五入
        int score = (int) Math.round(DecimalUtil.mul(problemScore, successRate));

        SubmitStatus resultStatus = SubmitStatus.STATUS_NULL;

        // 3.回写分数与状态
        BmOjSubmitDTO bmOjSubmitDTO = bmOjSubmitService.selectById(judgeContext.getBmSubmitId());
        if (Objects.nonNull(bmOjSubmitDTO)) {
            bmOjSubmitDTO.setScore(score);
            bmOjSubmitDTO.setCodeOutput(String.join(",", outCaseList));
            resultStatus = SubmitStatus.STATUS_ACCEPTED;
            bmOjSubmitDTO.setStatus(resultStatus);
            bmOjSubmitService.update(bmOjSubmitDTO);
        }

        // 4.回写提交量与AC量
        if (Objects.nonNull(bmOjSubmitDTO)) {
            if (problemScore == score) {
                bmOjProblemDTO.setProblemAcNum(bmOjProblemDTO.getProblemAcNum() + 1);
                bmOjProblemService.update(bmOjProblemDTO);
            } else {
                resultStatus = SubmitStatus.STATUS_WRONG_ANSWER;
                bmOjSubmitDTO.setStatus(resultStatus);
                bmOjSubmitService.update(bmOjSubmitDTO);
            }
        }

        // 回显缓存数据
        BmOJSubmitOperateVo bmOJSubmitOperateVo = RedisUtils.getCacheObject(redisKey);
        bmOJSubmitOperateVo.setUniqueId(judgeContext.getUniqueId());
        bmOJSubmitOperateVo.setStatus(resultStatus);
        bmOJSubmitOperateVo.setScore(score);
        bmOJSubmitOperateVo.setInputCaseList(bmOjCaseDTOList.stream().map(BmOjCaseDTO::getInputCase).collect(Collectors.toList()));
        bmOJSubmitOperateVo.setOutputCaseList(outCaseList);
        RedisUtils.setCacheObject(redisKey, bmOJSubmitOperateVo, Duration.ofMinutes(20));
    }

    /**
     * 同步错误
     *
     * @param redisKey redisKey
     * @param e 错误信息
     */
    private static void handlerSyncError(String redisKey, String e) {
        BmOJSubmitOperateVo bmOJSubmitOperateVo = RedisUtils.getCacheObject(redisKey);
        bmOJSubmitOperateVo.setStatus(SubmitStatus.STATUS_SYSTEM_ERROR);
        bmOJSubmitOperateVo.setErrorMsg(e);
        RedisUtils.setCacheObject(redisKey, bmOJSubmitOperateVo, Duration.ofMinutes(20));
    }

}
