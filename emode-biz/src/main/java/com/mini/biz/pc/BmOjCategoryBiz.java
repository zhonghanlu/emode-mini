package com.mini.biz.pc;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.common.utils.TreeUtils;
import com.mini.pc.service.BmOjCategoryService;
import com.mini.pojo.mapper.pc.BmOjCategoryStructMapper;
import com.mini.pojo.model.dto.pc.BmOjCategoryDTO;
import com.mini.pojo.model.edit.pc.BmOjCategoryEdit;
import com.mini.pojo.model.query.pc.BmOjCategoryQuery;
import com.mini.pojo.model.request.pc.BmOjCategoryRequest;
import com.mini.pojo.model.vo.pc.BmOjCategoryVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author zhl
 * @create 2025/4/21 14:41
 */
@Component
@RequiredArgsConstructor
public class BmOjCategoryBiz {

    private final BmOjCategoryService bmOjCategoryService;

    /**
     * 分页查询
     */
    public IPage<BmOjCategoryVo> page(BmOjCategoryQuery query) {
        IPage<BmOjCategoryDTO> bmOjCategoryDTOIPage = bmOjCategoryService.selectPage(query);
        IPage<BmOjCategoryVo> bmOjCategoryVoIPage = bmOjCategoryDTOIPage.convert(BmOjCategoryStructMapper.INSTANCE::dto2Vo);
        return TreeUtils.buildByPage(bmOjCategoryVoIPage);
    }

    /**
     * 新增
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(BmOjCategoryRequest request) {
        BmOjCategoryDTO bmOjCategoryDTO = BmOjCategoryStructMapper.INSTANCE.req2Dto(request);
        bmOjCategoryService.add(bmOjCategoryDTO);
    }

    /**
     * 删除
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(Long categoryId) {
        bmOjCategoryService.del(categoryId);
    }

    /**
     * 修改
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(BmOjCategoryEdit edit) {
        bmOjCategoryService.update(edit);
    }

    /**
     * 详情
     */
    public BmOjCategoryVo detail(Long categoryId) {
        return BmOjCategoryStructMapper.INSTANCE.entity2Vo(bmOjCategoryService.selectById(categoryId));
    }

    /**
     * 分类树
     */
    public List<BmOjCategoryVo> tree() {
        return TreeUtils.build(bmOjCategoryService.tree());
    }
}
