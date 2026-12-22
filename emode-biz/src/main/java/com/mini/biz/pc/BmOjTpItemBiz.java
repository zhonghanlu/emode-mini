package com.mini.biz.pc;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.service.BmOjProblemService;
import com.mini.pc.service.BmOjTestPaperService;
import com.mini.pc.service.BmOjTpItemService;
import com.mini.pojo.entity.pc.BmOjTpItem;
import com.mini.pojo.model.dto.pc.BmOjProblemDTO;
import com.mini.pojo.model.dto.pc.BmOjTestPaperDTO;
import com.mini.pojo.model.request.pc.BmOjTpItemRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Objects;

/**
 * @author zhl
 * @create 2025/4/24 10:57
 */
@Component
@RequiredArgsConstructor
public class BmOjTpItemBiz {

    private final BmOjTpItemService bmOjTpItemService;

    private final BmOjTestPaperService bmOjTestPaperService;

    private final BmOjProblemService bmOjProblemService;

    /**
     * 新增试卷问题
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(BmOjTpItemRequest request) {
        // 校验试卷与问题是否存在
        checkPaperAndProblemExist(request.getPaperId(), request.getProblemId());

        // 判断当前试卷是否有此题
        boolean exist = bmOjTpItemService.selectProblemExistByPIdAndPId(request.getPaperId(), request.getProblemId());
        if (exist) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前试卷已存在此题");
        }

        BmOjTpItem bmOjTpItem = new BmOjTpItem();
        bmOjTpItem.setId(IDGenerator.next());
        bmOjTpItem.setProblemId(request.getProblemId());
        bmOjTpItem.setTpId(request.getPaperId());

        bmOjTpItemService.batchSave(Collections.singletonList(bmOjTpItem));
    }

    /**
     * 删除试卷问题
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(Long paperId, Long problemId) {
        // 基础校验
        checkPaperAndProblemExist(paperId, problemId);

        // 删除当前试卷当前题
        bmOjTpItemService.delByPaperIdAndProblemId(paperId, problemId);
    }

    /**
     * 根据试卷id与问题id进行基础数据校验
     */
    private void checkPaperAndProblemExist(Long paperId, Long problemId) {
        BmOjTestPaperDTO bmOjTestPaperDTO = bmOjTestPaperService.selectById(paperId);
        if (Objects.isNull(bmOjTestPaperDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前试卷数据不存在");
        }

        BmOjProblemDTO bmOjProblemDTO = bmOjProblemService.selectById(problemId);
        if (Objects.isNull(bmOjProblemDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前问题数据不存在");
        }
    }
}
