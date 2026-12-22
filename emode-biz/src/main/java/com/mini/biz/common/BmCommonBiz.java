package com.mini.biz.common;

import com.mini.auth.entity.AuthUser;
import com.mini.auth.service.IAuthUserService;
import com.mini.base.service.ISysConfigService;
import com.mini.common.constant.RedisConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.UserType;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.utils.SmCryptoUtil;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.service.BmStudentService;
import com.mini.pc.service.BmOjUserService;
import com.mini.pojo.entity.pc.BmUserOj;
import com.mini.pojo.model.dto.org.BmStudentDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.mini.common.constant.RedisConstant.SYS_CONFIG_INIT_PASSWORD;

/**
 * @author zhl
 * @create 2025/8/28 16:25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmCommonBiz {

    private final BmStudentService bmStudentService;

    private final IAuthUserService authUserService;

    private final BmOjUserService bmOjUserService;

    private final ISysConfigService sysConfigService;

    private final TransactionTemplate transactionTemplate;

    /**
     * 批量生产OJ
     */
    public void batchGenderOj(List<Long> stuIdList) {
        List<BmStudentDTO> bmStudentDTOList = bmStudentService.selectByIdListAndOjNo(stuIdList);

        List<AuthUser> authUserList = new ArrayList<>();
        List<BmUserOj> bmUserOjList = new ArrayList<>();

        // 创建OJ账户
        String password = sysConfigService.searchByKey(SYS_CONFIG_INIT_PASSWORD);

        bmStudentDTOList.forEach(item -> {
            AuthUser authUser = new AuthUser();
            authUser.setId(IDGenerator.next());
            // 生产OJ尾号
            long no = RedisUtils.incrAtomicValue(RedisConstant.STU_OJ_SUFFIX);
            authUser.setUsername(item.getStuName() + "#" + no);
            authUser.setPassword(SmCryptoUtil.doHashValue(password));
            authUser.setNickname(item.getStuName());
            authUser.setSex(item.getStuSex());
            authUser.setAvatarId(item.getStuAvatarId());
            authUser.setPhone("");
            authUser.setUserType(UserType.PC);
            authUser.setDelFlag(Delete.NO);
            authUserList.add(authUser);

            BmUserOj bmUserOj = new BmUserOj();
            bmUserOj.setId(IDGenerator.next());
            bmUserOj.setStuId(item.getId());
            bmUserOj.setUserId(authUser.getId());
            bmUserOjList.add(bmUserOj);

            item.setOjFlag(YesOrNo.YES);
        });

        authUserService.batchSave(authUserList);
        bmOjUserService.batchSave(bmUserOjList);
        bmStudentService.batchUpdate(bmStudentDTOList);
    }

    /**
     * 生成学生OJ账户
     */
    public void genderStuOjAccount(Long stuId) {
        transactionTemplate.execute(status -> {
            try {
                batchGenderOj(Collections.singletonList(stuId));
                return null;
            } catch (Exception e) {
                status.setRollbackOnly();
                throw new RuntimeException(e);
            }
        });
    }

}
