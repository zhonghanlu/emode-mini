package com.mini.biz.pc;

import com.mini.pc.service.BmOjPOptionService;
import com.mini.pojo.model.edit.pc.BmOjPOptionEdit;
import com.mini.pojo.model.request.pc.BmOjOptionDetailRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author zhl
 * @create 2025/4/22 16:34
 */
@Component
@RequiredArgsConstructor
public class BmOjPOptionBiz {

    private final BmOjPOptionService bmOjPOptionService;

    /**
     * 选项修改
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateOption(BmOjPOptionEdit edit) {
        bmOjPOptionService.update(edit);
    }

    /**
     * 选项新增
     */
    @Transactional(rollbackFor = Exception.class)
    public Long addOption(BmOjOptionDetailRequest request) {
        return bmOjPOptionService.add(request);
    }

    /**
     * 选项删除
     */
    @Transactional(rollbackFor = Exception.class)
    public void delOption(Long optionId) {
        bmOjPOptionService.remove(optionId);
    }

}
