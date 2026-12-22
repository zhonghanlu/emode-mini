package com.mini.biz.manager.operate;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.manager.service.BmPatriarchService;
import com.mini.manager.service.BmPullNewService;
import com.mini.pojo.mapper.operate.BmPullNewStructMapper;
import com.mini.pojo.model.dto.operate.BmPullNewDTO;
import com.mini.pojo.model.dto.org.BmPatriarchDTO;
import com.mini.pojo.model.edit.operate.BmPullNewEdit;
import com.mini.pojo.model.query.operate.BmPullNewQuery;
import com.mini.pojo.model.request.operate.BmPullNewRequest;
import com.mini.pojo.model.vo.operate.BmPullNewVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author zhl
 * @create 20:25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmPullNewBiz {

    private final BmPullNewService bmPullNewService;

    private final BmPatriarchService bmPatriarchService;

    /**
     * 分页
     */
    public IPage<BmPullNewVo> page(BmPullNewQuery query) {
        IPage<BmPullNewDTO> page = bmPullNewService.page(query);
        return page.convert(BmPullNewStructMapper.INSTANCE::dto2Vo);
    }

    /**
     * 获取当条拉新详情
     */
    public BmPullNewVo getEntityById(Long id) {
        BmPullNewDTO bmPullNewDTO = bmPullNewService.selectById(id);
        return BmPullNewStructMapper.INSTANCE.dto2Vo(bmPullNewDTO);
    }

    /**
     * 新增拉新信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void insert(BmPullNewRequest request) {
        bmPullNewService.add(BmPullNewStructMapper.INSTANCE.req2Dto(request));

        // 处理用户账户拉新金额
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectById(request.getSourcePatriarchId());
        bmPatriarchDTO.setPullAmount(bmPatriarchDTO.getPullAmount() + request.getReward());
        bmPatriarchService.update(bmPatriarchDTO);
    }

    /**
     * 删除单条信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(long id) {
        bmPullNewService.del(id);
    }

    /**
     * 修改信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(BmPullNewEdit edit) {
        // 处理用户账户拉新金额 先减去之前的再加上新修改的
        BmPullNewDTO bmPullNewDTO = bmPullNewService.selectById(edit.getId());
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectById(edit.getSourcePatriarchId());

        // 最终拉新金额
        int resPullAmount = bmPatriarchDTO.getPullAmount() - bmPullNewDTO.getReward() + edit.getReward();
        bmPatriarchDTO.setPullAmount(resPullAmount);
        bmPatriarchService.update(bmPatriarchDTO);

        // 更新列表数据
        bmPullNewService.update(BmPullNewStructMapper.INSTANCE.edit2Dto(edit));
    }

}
