package com.emode.biz.example;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.biz.file.CommonFileBiz;
import com.emode.example.demo.mapperstruct.DemoItemStructMapper;
import com.emode.example.demo.model.dto.DemoItemDTO;
import com.emode.example.demo.model.edit.DemoItemEdit;
import com.emode.example.demo.model.query.DemoItemQuery;
import com.emode.example.demo.model.request.DemoItemRequest;
import com.emode.example.demo.model.vo.DemoItemVo;
import com.emode.example.demo.service.IDemoItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * CRUD 模板示例业务编排
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DemoItemBiz {

    private final IDemoItemService demoItemService;

    private final CommonFileBiz commonFileBiz;

    /**
     * 新增
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(DemoItemRequest request) {
        DemoItemDTO dto = DemoItemStructMapper.INSTANCE.request2Dto(request);
        demoItemService.insert(dto);
    }

    /**
     * 修改
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(DemoItemEdit edit) {
        DemoItemDTO dto = DemoItemStructMapper.INSTANCE.edit2Dto(edit);
        demoItemService.update(dto);
    }

    /**
     * 删除
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(long id) {
        demoItemService.del(id);
    }

    /**
     * 分页
     */
    public IPage<DemoItemVo> page(DemoItemQuery query) {
        return demoItemService.selectPage(query).convert(DemoItemStructMapper.INSTANCE::dto2Vo);
    }

    /**
     * 详情
     */
    public DemoItemVo detail(long id) {
        return DemoItemStructMapper.INSTANCE.dto2Vo(demoItemService.getById(id));
    }

    /**
     * 文件上传示例（复用统一文件服务）
     */
    public long upload(MultipartFile file) {
        return commonFileBiz.singleFileUpload(file);
    }
}
