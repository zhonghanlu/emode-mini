package com.mini.biz.pc;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.pc.service.BmOjLabelService;
import com.mini.pojo.mapper.pc.BmOjLabelStructMapper;
import com.mini.pojo.model.dto.pc.BmOjLabelDTO;
import com.mini.pojo.model.edit.pc.BmOjLabelEdit;
import com.mini.pojo.model.query.pc.BmOjLabelQuery;
import com.mini.pojo.model.request.pc.BmOjLabelRequest;
import com.mini.pojo.model.vo.pc.BmOjLabelVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/21 16:15
 */
@Component
@RequiredArgsConstructor
public class BmOjLabelBiz {

    private final BmOjLabelService bmOjLabelService;

    /**
     * 分页查询
     */
    public IPage<BmOjLabelVo> page(BmOjLabelQuery query) {
        IPage<BmOjLabelDTO> bmOjLabelDTOIPage = bmOjLabelService.selectPage(query);
        return bmOjLabelDTOIPage.convert(BmOjLabelStructMapper.INSTANCE::dto2Vo);
    }

    /**
     * 新增
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(BmOjLabelRequest request) {
        BmOjLabelDTO bmOjLabelDTO = BmOjLabelStructMapper.INSTANCE.req2Dto(request);
        bmOjLabelService.add(bmOjLabelDTO);
    }

    /**
     * 删除
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(Long labelId) {
        bmOjLabelService.del(labelId);
    }

    /**
     * 修改
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(BmOjLabelEdit edit) {
        bmOjLabelService.update(edit);
    }

    /**
     * 详情
     */
    public BmOjLabelVo detail(Long labelId) {
        return BmOjLabelStructMapper.INSTANCE.entity2Vo(bmOjLabelService.selectById(labelId));
    }

    /**
     * 根据分类id查询标签列表
     */
    public List<BmOjLabelVo> labelList(Long categoryId) {
        return BmOjLabelStructMapper.INSTANCE.dtoList2VoList(bmOjLabelService.labelList(categoryId));
    }
}
