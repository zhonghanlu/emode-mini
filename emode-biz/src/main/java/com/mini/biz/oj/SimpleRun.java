package com.mini.biz.oj;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.oj.judge.simple.BmSimpleInput;
import com.mini.oj.judge.simple.BmSimpleResult;
import com.mini.pc.service.BmOjAnswerService;
import com.mini.pc.service.BmOjProblemService;
import com.mini.pojo.model.dto.pc.BmOjAnswerDTO;
import com.mini.pojo.model.dto.pc.BmOjProblemDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2025/4/29 14:40
 * @desc 基础题目运行 单选 判断 多选
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SimpleRun {

    private final BmOjProblemService bmOjProblemService;

    private final BmOjAnswerService bmOjAnswerService;

    /**
     * 单题 根据用户输入 判断是否正确
     */
    public BmSimpleResult singleRun(BmSimpleInput bmSimpleInput) {
        Long problemId = bmSimpleInput.getProblemId();
        List<Long> inputList = bmSimpleInput.getInput();

        // 获取问题主体
        BmOjProblemDTO bmOjProblemDTO = bmOjProblemService.selectById(problemId);
        if (Objects.isNull(bmOjProblemDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "问题不存在");
        }

        // 获取问题答案
        List<BmOjAnswerDTO> bmOjAnswerDTOList = bmOjAnswerService.selectByProblemIdForDto(problemId);
        if (CollectionUtils.isEmpty(bmOjAnswerDTOList)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "答案不存在,无法进行判题");
        }

        // 不同题目类型进行判题
        switch (bmOjProblemDTO.getProblemType()) {
            case S_CHOICE:
            case ESTIMATE:
            case M_CHOICE:
                List<Long> answerOptionIdList = bmOjAnswerDTOList.stream().map(BmOjAnswerDTO::getAnswerOptionId).collect(Collectors.toList());
                List<String> answerVal = bmOjAnswerDTOList.stream().map(BmOjAnswerDTO::getAnswerVal).collect(Collectors.toList());
                return buildResult(CollectionUtils.isEqualCollection(inputList, answerOptionIdList),
                        problemId,
                        inputList,
                        answerVal,
                        answerOptionIdList);
            default:
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "问题类型错误");
        }
    }


    /**
     * 多题 根据用户输入 批量判断是否正确
     */
    public List<BmSimpleResult> multipleRun(List<BmSimpleInput> bmSimpleInputList) {
        List<BmSimpleResult> bmSimpleResultList = new ArrayList<>();

        List<Long> problemIdList = bmSimpleInputList.stream().map(BmSimpleInput::getProblemId).collect(Collectors.toList());
        // 获取所有问题实体
        List<BmOjProblemDTO> bmOjProblemDTOList = bmOjProblemService.selectByIdList(problemIdList);
        if (CollectionUtils.isEmpty(bmOjProblemDTOList) || bmOjProblemDTOList.size() != problemIdList.size()) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "入参数据有误，部分问题不存在");
        }

        // 获取所有问题答案
        List<BmOjAnswerDTO> bmOjAnswerDTOList = bmOjAnswerService.selectByProblemIdList(problemIdList);

        // 根据问题id进行分组
        Map<Long, BmOjProblemDTO> problemForMap = bmOjProblemDTOList
                .stream()
                .collect(Collectors.toMap(BmOjProblemDTO::getId, v -> v));
        Map<Long, BmSimpleInput> problemInputForMap = bmSimpleInputList
                .stream()
                .collect(Collectors.toMap(BmSimpleInput::getProblemId, v -> v));
        Map<Long, List<BmOjAnswerDTO>> problemAnswerForMap = bmOjAnswerDTOList
                .stream()
                .collect(Collectors.groupingBy(BmOjAnswerDTO::getProblemId));

        // 循环处理
        problemInputForMap.forEach((key, value) -> {
            List<BmOjAnswerDTO> ojAnswerDTOList = problemAnswerForMap.get(key);
            if (CollectionUtils.isEmpty(ojAnswerDTOList)) {
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "入参数据有误，问题答案不存在,题号：" + key);
            }

            // 获取问题
            BmOjProblemDTO bmOjProblemDTO = problemForMap.get(key);

            switch (bmOjProblemDTO.getProblemType()) {
                case S_CHOICE:
                case ESTIMATE:
                case M_CHOICE:
                    List<Long> answerIdList = bmOjAnswerDTOList.stream().map(BmOjAnswerDTO::getAnswerOptionId).collect(Collectors.toList());
                    List<String> answerVal = bmOjAnswerDTOList.stream().map(BmOjAnswerDTO::getAnswerVal).collect(Collectors.toList());
                    List<Long> inputList = value.getInput();
                    BmSimpleResult bmSimpleResult = buildResult(CollectionUtils.isEqualCollection(inputList, answerIdList),
                            key,
                            inputList,
                            answerVal,
                            answerIdList);
                    bmSimpleResultList.add(bmSimpleResult);
                    break;
                default:
                    throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "问题类型错误");
            }
        });
        return bmSimpleResultList;
    }

    /**
     * 构建结果
     */
    private BmSimpleResult buildResult(boolean result, Long problemId, List<Long> input, List<String> answer, List<Long> answerIdList) {
        return BmSimpleResult.builder()
                .result(result)
                .problemId(problemId)
                .input(input)
                .answer(answer)
                .answerIdList(answerIdList)
                .build();
    }

}
