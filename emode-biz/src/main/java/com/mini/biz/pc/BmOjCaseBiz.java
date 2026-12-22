package com.mini.biz.pc;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.pc.service.BmOjCaseService;
import com.mini.pc.service.BmOjProblemService;
import com.mini.pojo.model.dto.pc.BmOjProblemDTO;
import com.mini.pojo.model.edit.pc.BmOjCaseEdit;
import com.mini.pojo.model.request.pc.BmOjCaseDetailRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * @author zhl
 * @create 2025/4/22 16:35
 */
@Component
@RequiredArgsConstructor
public class BmOjCaseBiz {

    private final BmOjCaseService bmOjCaseService;

    private final BmOjProblemService bmOjProblemService;

    /**
     * 用例修改
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateCase(BmOjCaseEdit edit) {
        checkProblem(edit.getProblemId());
        bmOjCaseService.update(edit);
    }

    /**
     * 用例新增
     */
    @Transactional(rollbackFor = Exception.class)
    public void addCase(BmOjCaseDetailRequest request) {
        checkProblem(request.getProblemId());
        bmOjCaseService.add(request);
    }

    /**
     * 用例删除
     */
    @Transactional(rollbackFor = Exception.class)
    public void delCase(Long caseId) {
        bmOjCaseService.remove(caseId);
    }

    /**
     * 检查问题是否存在
     */
    private void checkProblem(Long problemId) {
        BmOjProblemDTO bmOjProblemDTO = bmOjProblemService.selectById(problemId);
        if (Objects.isNull(bmOjProblemDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "问题不存在");
        }
    }

}
