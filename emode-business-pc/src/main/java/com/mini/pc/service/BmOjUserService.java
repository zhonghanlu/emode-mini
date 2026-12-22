package com.mini.pc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mini.pojo.entity.pc.BmUserOj;

import java.util.List;

/**
 * <p>
 * 学生OJ账户表 服务类
 * </p>
 *
 * @author zhl
 * @since 2025-04-24
 */
public interface BmOjUserService extends IService<BmUserOj> {

    BmUserOj selectByUserId(Long id);

    void batchSave(List<BmUserOj> bmUserOjList);

    BmUserOj selectByStuId(long id);
}
