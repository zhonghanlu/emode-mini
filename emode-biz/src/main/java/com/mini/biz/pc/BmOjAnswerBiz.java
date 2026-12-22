package com.mini.biz.pc;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.str.ProblemType;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.pc.service.BmOjAnswerService;
import com.mini.pc.service.BmOjPOptionService;
import com.mini.pc.service.BmOjProblemService;
import com.mini.pojo.entity.pc.BmOjPOption;
import com.mini.pojo.model.dto.pc.BmOjProblemDTO;
import com.mini.pojo.model.edit.pc.BmOjAnswerEdit;
import com.mini.pojo.model.request.pc.BmOjAnswerRequest;
import com.mini.pojo.model.vo.pc.BmOjAnswerDetailVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * @author zhl
 * @create 2025/4/22 16:34
 */
@Component
@RequiredArgsConstructor
public class BmOjAnswerBiz {

    private final BmOjProblemService bmOjProblemService;

    private final BmOjAnswerService bmOjAnswerService;

    private final BmOjPOptionService bmOjPOptionService;

    /**
     * 答案修改
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAnswer(BmOjAnswerEdit edit) {
        BmOjProblemDTO bmOjProblemDTO = bmOjProblemService.selectById(edit.getProblemId());
        if (Objects.isNull(bmOjProblemDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "问题不存在");
        }
        if (StringUtils.isBlank(edit.getAnswerVal())) {
            BmOjPOption bmOjPOption = bmOjPOptionService.selectById(edit.getAnswerOptionId());
            edit.setAnswerVal(Objects.nonNull(bmOjPOption) ? bmOjPOption.getProblemOContent() : "");
        }
        bmOjAnswerService.update(edit);
    }

    /**
     * 答案新增
     */
    @Transactional(rollbackFor = Exception.class)
    public void addAnswer(BmOjAnswerRequest request) {
        List<BmOjAnswerDetailVo> bmOjAnswerDetailVoList = bmOjAnswerService.selectByProblemId(request.getProblemId());

        BmOjProblemDTO bmOjProblemDTO = bmOjProblemService.selectById(request.getProblemId());
        if (Objects.isNull(bmOjProblemDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "问题不存在");
        }

        if (!bmOjProblemDTO.getProblemType().equals(ProblemType.M_CHOICE)
                && !bmOjAnswerDetailVoList.isEmpty()) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "非多选题答案只能新增一个");
        }

        if (StringUtils.isBlank(request.getAnswerVal())) {
            BmOjPOption bmOjPOption = bmOjPOptionService.selectById(request.getAnswerOptionId());
            request.setAnswerVal(Objects.nonNull(bmOjPOption) ? bmOjPOption.getProblemOContent() : "");
        }

        bmOjAnswerService.add(request);
    }

    /**
     * 答案删除
     */
    @Transactional(rollbackFor = Exception.class)
    public void delAnswer(Long answerId) {
        bmOjAnswerService.remove(answerId);
    }

}
