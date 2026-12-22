package com.mini.biz.pc;

import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.LoginUtils;
import com.mini.pc.service.BmOjProblemExplainService;
import com.mini.pojo.mapper.pc.BmOjProblemExplainStructMapper;
import com.mini.pojo.model.dto.pc.BmOjProblemExplainDTO;
import com.mini.pojo.model.edit.pc.BmOjProblemExplainEdit;
import com.mini.pojo.model.request.pc.BmOjProblemExplainRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * @author zhl
 * @create 2025/6/17 13:56
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmOjProblemExplainBiz {

    private final BmOjProblemExplainService bmOjProblemExplainService;

    /**
     * 新增题解
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(BmOjProblemExplainRequest request) {
        Long userId = LoginUtils.getUserId();
        String username = LoginUtils.getUsername();
        BmOjProblemExplainDTO bmOjProblemExplainDTO = BmOjProblemExplainStructMapper.INSTANCE.req2Dto(request);

        bmOjProblemExplainDTO.setExplainId(userId);
        bmOjProblemExplainDTO.setExplainUsername(username);

        bmOjProblemExplainService.add(bmOjProblemExplainDTO);
    }

    /**
     * 修改题解
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(BmOjProblemExplainEdit edit) {
        BmOjProblemExplainDTO bmOjProblemExplainDTO = checkPermission(edit.getId());

        bmOjProblemExplainDTO.setExplainContent(edit.getExplainContent());
        bmOjProblemExplainService.update(bmOjProblemExplainDTO);

    }

    /**
     * 删除题解
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(Long explainId) {
        checkPermission(explainId);

        bmOjProblemExplainService.del(explainId);
    }

    /**
     * 是否有修改的许可
     */
    @NotNull
    private BmOjProblemExplainDTO checkPermission(Long explainId) {
        Long userId = LoginUtils.getUserId();
        BmOjProblemExplainDTO bmOjProblemExplainDTO = bmOjProblemExplainService.selectById(explainId);

        if (Objects.isNull(bmOjProblemExplainDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前待修改题解不存在");
        }

        if (!bmOjProblemExplainDTO.getExplainId().equals(userId)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前用户没有权限修改此题解");
        }
        return bmOjProblemExplainDTO;
    }
}
