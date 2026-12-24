package com.emode.biz.auth;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emode.auth.mapperstruct.AuthPermissionStructMapper;
import com.emode.auth.mapperstruct.AuthUserRoleStructMapper;
import com.emode.auth.mapperstruct.AuthUserStructMapper;
import com.emode.auth.model.dto.*;
import com.emode.auth.model.edit.AuthUserEdit;
import com.emode.auth.model.edit.AuthUserPasswordEdit;
import com.emode.auth.model.query.AuthUserQuery;
import com.emode.auth.model.request.AuthLoginRequest;
import com.emode.auth.model.request.AuthRegisterRequest;
import com.emode.auth.model.request.AuthUserRequest;
import com.emode.auth.model.request.AuthUserRoleRequest;
import com.emode.auth.model.vo.AuthUserDetailRouterVo;
import com.emode.auth.model.vo.AuthUserDetailVo;
import com.emode.auth.model.vo.AuthUserVo;
import com.emode.auth.service.IAuthPermissionService;
import com.emode.auth.service.IAuthRoleService;
import com.emode.auth.service.IAuthUserService;
import com.emode.base.model.dto.SysLoginOptDTO;
import com.emode.base.service.ISysLoginOptService;
import com.emode.common.constant.ErrorCodeConstant;
import com.emode.common.constant.LoginConstant;
import com.emode.common.constant.RedisConstant;
import com.emode.common.constant.UserConstant;
import com.emode.common.enums.str.LoginOptType;
import com.emode.common.enums.str.UserQueryType;
import com.emode.common.enums.str.UserType;
import com.emode.common.enums.str.YesOrNo;
import com.emode.common.exception.service.EModeServiceException;
import com.emode.common.model.LoginModel;
import com.emode.common.model.LoginUser;
import com.emode.common.utils.LoginUtils;
import com.emode.common.utils.SmCryptoUtil;
import com.emode.common.utils.SmHutoolUtil;
import com.emode.common.utils.TreeUtils;
import com.emode.common.utils.http.ServletUtil;
import com.emode.common.utils.redis.RedisUtils;
import com.emode.core.config.properties.CaptchaProperties;
import com.emode.core.config.properties.LoginSecurityProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2024/5/14 16:34
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SysUserBiz {

    private final IAuthUserService authUserService;

    private final CaptchaProperties captchaProperties;

    private final ISysLoginOptService asyncLoginOptService;

    private final IAuthPermissionService authPermissionService;

    private final IAuthRoleService authRoleService;

    private final LoginSecurityProperties loginSecurityProperties;

    /**
     * 新增用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(AuthUserRequest request) {
        AuthUserDTO authUserDTO = AuthUserStructMapper.INSTANCE.request2Dto(request);
        // 前端传入 sm2 的加密密文
        String password = SmHutoolUtil.sm2DecryptStr(authUserDTO.getPassword());
        // 对密码进行解密做 hash
        authUserDTO.setPassword(SmCryptoUtil.doHashValue(password));
        // 管理员创建的用户标记为仍使用初始密码，登录后仅做修改提示
        authUserDTO.setPasswordChangeRequired(YesOrNo.YES);
        authUserService.insert(authUserDTO);
    }

    /**
     * 修改用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(AuthUserEdit edit) {
        if (LoginUtils.isSuperAdmin(edit.getId())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "超级管理员不可修改");
        }

        AuthUserDTO authUserDTO = AuthUserStructMapper.INSTANCE.edit2Dto(edit);
        authUserService.update(authUserDTO);
        // 关联角色
        if (CollectionUtils.isNotEmpty(edit.getRoleList())) {
            AuthUserRoleDTO authUserRoleDTO = new AuthUserRoleDTO();
            authUserRoleDTO.setId(edit.getId());

            List<String> roleCodeList = edit.getRoleList();
            List<AuthRoleDTO> authRoleDTOList = authRoleService.getRoleByCodeList(roleCodeList);
            List<Long> roleIdList = authRoleDTOList.stream().map(AuthRoleDTO::getId).collect(Collectors.toList());
            authUserRoleDTO.setRoleIdList(roleIdList);
            authUserService.relationUserAndRole(authUserRoleDTO);
        }
    }

    /**
     * 分页查询
     */
    public IPage<AuthUserVo> page(AuthUserQuery query) {
        IPage<AuthUserDTO> authUserDTOIPage = authUserService.selectPage(query);
        return authUserDTOIPage.convert(AuthUserStructMapper.INSTANCE::dto2Vo);
    }

    /**
     * 用户角色关联关系
     */
    @Transactional(rollbackFor = Exception.class)
    public void relationUserRole(AuthUserRoleRequest request) {
        if (LoginUtils.isSuperAdmin(request.getId())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "超级管理员不可修改");
        }
        AuthUserRoleDTO authUserRoleDTO = AuthUserRoleStructMapper.INSTANCE.req2Dto(request);
        authUserService.relationUserAndRole(authUserRoleDTO);
    }

    /**
     * 根据查询类型查询用户详细信息
     */
    public AuthUserDetailVo getUserRolePermissionById(long id, UserQueryType type) {
        AuthUserDetailDTO authUserDetailDTO = new AuthUserDetailDTO();
        switch (type) {
            case ALL:
                authUserDetailDTO = authUserService.getUserRolePermissionById(id);
                break;
            case ROLE:
                authUserDetailDTO = authUserService.getUserRoleById(id);
                break;
            case PERMISSION:
                authUserDetailDTO = authUserService.getUserPermissionById(id);
                break;
            case BASE:
                authUserDetailDTO = authUserService.getUserById(id);
                break;
            default:
                break;
        }
        return AuthUserStructMapper.INSTANCE.dtoDetail2Vo(authUserDetailDTO);
    }

    /**
     * 登录,三端登录汇总
     */
    public LoginModel login(AuthLoginRequest request) {

        if (Objects.isNull(request.getUserType())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "登录端类型不能为空");
        }

        String accountKey = buildLoginAccountKey(request.getUserType(), request.getUsername());
        String failKey = RedisConstant.LOGIN_FAIL_KEY + accountKey;
        String lockKey = RedisConstant.LOGIN_LOCK_KEY + accountKey;

        // 校验账号是否因连续登录失败被锁定
        checkAccountLocked(request.getUsername(), lockKey);

        // 校验验证码
        if (captchaProperties.isEnabled()) {
            if (Objects.isNull(request.getUuid()) || StringUtils.isBlank(request.getCode())) {
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "验证码不能为空");
            }
            checkCaptcha(request.getCode(), request.getUuid());
        }

        // 根据用户类型查询账户是否存在
        AuthUserDTO authUserDTO = authUserService.getUserByUsernameAndUserType(request.getUsername(), request.getUserType());

        if (Objects.isNull(authUserDTO)) {
            throw handleLoginFailure(request.getUsername(), failKey, lockKey);
        }

        // 校验账户密码  sm2解密之后再进行hash，一致则为相同
        if (ObjectUtils.notEqual(SmCryptoUtil.doHashValue(SmHutoolUtil.sm2DecryptStr(request.getPassword())), authUserDTO.getPassword())) {
            throw handleLoginFailure(authUserDTO.getUsername(), failKey, lockKey);
        }

        // 登录成功后清理失败计数与锁定标记
        RedisUtils.deleteObject(failKey);
        RedisUtils.deleteObject(lockKey);

        // 是否提示修改初始密码（仅提示，不阻断登录）
        YesOrNo passwordChangeRequired = Objects.isNull(authUserDTO.getPasswordChangeRequired())
                ? YesOrNo.NO : authUserDTO.getPasswordChangeRequired();

        // 执行登录逻辑（多端 token：userType 区分 pc / manager / mini）
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(authUserDTO.getId());
        loginUser.setUsername(authUserDTO.getUsername());
        loginUser.setUserType(request.getUserType());
        loginUser.setPasswordChangeRequired(passwordChangeRequired);
        loginUser.setMenuPermission(authUserService.getUserPermissionByIdForSet(authUserDTO.getId()));
        loginUser.setRolePermission(authUserService.getUserRoleByIdForSet(authUserDTO.getId()));
        LoginUtils.loginByDevice(loginUser, request.getUserType(), request.getDeviceBy());

        // 删除验证码
        if (captchaProperties.isEnabled()) {
            String redisKey = RedisConstant.CAPTCHA_CODE_KEY + request.getUuid();
            RedisUtils.deleteObject(redisKey);
        }

        // 记录登录日志
        SysLoginOptDTO dto = SysLoginOptDTO.builder().username(loginUser.getUsername())
                .request(ServletUtil.getRequest())
                .optType(LoginOptType.LOGIN)
                .status(YesOrNo.YES)
                .optMsg(LoginConstant.LOGIN_SUCCESS)
                .build();
        asyncLoginOptService.addLoginOptInfo(dto);

        // 封装数据返回
        return LoginModel.builder()
                .token(StpUtil.getTokenValue())
                .passwordChangeRequired(passwordChangeRequired)
                .build();
    }

    /**
     * 构建登录失败计数与锁定使用的账号标识
     */
    private String buildLoginAccountKey(UserType userType, String username) {
        return userType.getStringValue()
                + RedisConstant.PLACEHOLDER
                + username.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 校验账号是否处于登录失败锁定状态
     */
    private void checkAccountLocked(String username, String lockKey) {
        long lockTtl = RedisUtils.getTimeToLive(lockKey);
        if (lockTtl > 0 || lockTtl == -1) {
            long waitMinutes = lockTtl > 0
                    ? Math.max(1L, (lockTtl + 59999L) / 60000L)
                    : Math.max(1, loginSecurityProperties.getLockMinutes());
            recordLoginOpt(username, LoginConstant.ACCOUNT_LOCKED);
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR,
                    "登录失败次数过多，请" + waitMinutes + "分钟后再试");
        }
    }

    /**
     * 处理登录失败：累计失败次数，达到阈值后锁定账号
     */
    private EModeServiceException handleLoginFailure(String username, String failKey, String lockKey) {
        int maxFailCount = Math.max(1, loginSecurityProperties.getMaxFailCount());
        int lockMinutes = Math.max(1, loginSecurityProperties.getLockMinutes());
        Integer cacheFailCount = RedisUtils.getCacheObject(failKey);
        int failCount = (Objects.isNull(cacheFailCount) ? 0 : cacheFailCount) + 1;
        RedisUtils.setCacheObject(failKey, failCount, Duration.ofMinutes(lockMinutes));
        if (failCount >= maxFailCount) {
            RedisUtils.setCacheObject(lockKey, "1", Duration.ofMinutes(lockMinutes));
            RedisUtils.deleteObject(failKey);
            recordLoginOpt(username, LoginConstant.ACCOUNT_LOCKED);
            return new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR,
                    "登录失败次数过多，请" + lockMinutes + "分钟后再试");
        }
        recordLoginOpt(username, LoginConstant.ACCOUNT_PASSWORD_ERROR);
        return new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "用户名或密码错误");
    }

    private void recordLoginOpt(String username, String optMsg) {
        SysLoginOptDTO dto = SysLoginOptDTO.builder().username(username)
                .request(ServletUtil.getRequest())
                .optType(LoginOptType.LOGIN)
                .status(YesOrNo.NO)
                .optMsg(optMsg)
                .build();
        asyncLoginOptService.addLoginOptInfo(dto);
    }

    /**
     * 校验验证码
     */
    private void checkCaptcha(String code, String uuid) {
        String redisKey = RedisConstant.CAPTCHA_CODE_KEY + uuid;
        String cacheCode = String.valueOf(
                Objects.nonNull(RedisUtils.getCacheObject(redisKey)) ? RedisUtils.getCacheObject(redisKey) : ""
        );
        if (StringUtils.isBlank(cacheCode)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "验证码已失效");
        }
        if (ObjectUtils.notEqual(cacheCode, code)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "验证码有误");
        }
    }

    /**
     * 登录之后获取用户基本信息
     */
    public AuthUserDetailVo getUserInfoBase() {
        LoginUser loginUser = LoginUtils.getLoginUser();
        Long userId = loginUser.getUserId();
        AuthUserDetailDTO authUserDetailDTO;
        // 小程序不需要权限，不做动态
        if (UserType.MINI.equals(loginUser.getUserType())) {
            authUserDetailDTO = authUserService.getUserById(userId);
        } else {
            authUserDetailDTO = authUserService.getUserRolePermissionById(userId);
        }
        AuthUserDetailVo authUserDetailVo = AuthUserStructMapper.INSTANCE.dtoDetail2Vo(authUserDetailDTO);
        authUserDetailVo.setPermissionList(loginUser.getMenuPermission());
        authUserDetailVo.setRoleList(loginUser.getRolePermission());
        authUserDetailVo.setPasswordChangeRequired(Objects.isNull(loginUser.getPasswordChangeRequired())
                ? YesOrNo.NO : loginUser.getPasswordChangeRequired());
        return authUserDetailVo;
    }


    /**
     * 登出操作
     */
    public void logout() {
        try {
            LoginUser loginUser = LoginUtils.getLoginUser();

            // 记录登出日志
            SysLoginOptDTO dto = SysLoginOptDTO.builder().username(loginUser.getUsername())
                    .request(ServletUtil.getRequest())
                    .optType(LoginOptType.LOGOUT)
                    .status(YesOrNo.YES)
                    .optMsg(LoginConstant.LOGOUT_SUCCESS)
                    .build();
            asyncLoginOptService.addLoginOptInfo(dto);
        } finally {
            StpUtil.logout();
        }
    }

    /**
     * 用户注册操作 针对PC端
     */
    public void register(AuthRegisterRequest request) {

        if (UserType.MINI.equals(request.getUserType())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "暂不支持小程序注册");
        }

        AuthUserDTO authUserDTO = AuthUserStructMapper.INSTANCE.reqRegister2Dto(request);
        // 前端传入 sm2 的加密密文
        String password = SmHutoolUtil.sm2DecryptStr(authUserDTO.getPassword());
        // 对密码进行解密做 hash
        authUserDTO.setPassword(SmCryptoUtil.doHashValue(password));
        // 注册用户自行设置密码，无需提示修改密码
        authUserDTO.setPasswordChangeRequired(YesOrNo.NO);
        authUserService.insert(authUserDTO);
    }

    /**
     * 获取当前登录人的路由信息
     */
    public List<AuthUserDetailRouterVo> getUserInfoRouter() {
        List<AuthUserDetailRouterVo> authUserDetailRouterVoList;
        Long userId = LoginUtils.getUserId();
        if (UserConstant.SUPER_ADMIN_ID.equals(userId)) {
            authUserDetailRouterVoList = AuthPermissionStructMapper.INSTANCE.dtoList2RouterVoList(authPermissionService.selectAll());
        } else {
            List<AuthPermissionDTO> authPermissionDTOList = authUserService.getUserPermissionById(userId).getAuthPermissionDTOList();
            authUserDetailRouterVoList = AuthPermissionStructMapper.INSTANCE.dtoList2RouterVoList(authPermissionDTOList);
        }
        return TreeUtils.build(authUserDetailRouterVoList);
    }

    /**
     * 修改密码
     */
    public void updatePassword(AuthUserPasswordEdit edit) {
        // 仅允许修改当前登录用户自己的密码，忽略前端传入的 id
        edit.setId(LoginUtils.getUserId());
        authUserService.updatePassword(edit);
        // 改密成功后同步清理会话中的初始密码提示标记
        LoginUser loginUser = LoginUtils.getLoginUser();
        if (Objects.nonNull(loginUser) && YesOrNo.YES.equals(loginUser.getPasswordChangeRequired())) {
            loginUser.setPasswordChangeRequired(YesOrNo.NO);
            LoginUtils.setLoginUser(loginUser);
        }
    }
}
