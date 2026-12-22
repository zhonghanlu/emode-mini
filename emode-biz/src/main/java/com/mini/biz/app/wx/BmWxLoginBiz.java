package com.mini.biz.app.wx;

import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mini.app.service.BmUserPatriarchService;
import com.mini.app.service.BmWxPatriarchService;
import com.mini.app.service.BmWxService;
import com.mini.auth.model.dto.AuthUserDTO;
import com.mini.auth.service.IAuthUserService;
import com.mini.base.model.dto.SysLoginOptDTO;
import com.mini.base.service.ISysLoginOptService;
import com.mini.biz.common.BmRandomAvatarBiz;
import com.mini.common.config.properties.WxProperties;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LoginConstant;
import com.mini.common.constant.WxConstant;
import com.mini.common.enums.WxType;
import com.mini.common.enums.str.*;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.model.LoginModel;
import com.mini.common.model.LoginUser;
import com.mini.common.utils.LoginUtils;
import com.mini.common.utils.SmHutoolUtil;
import com.mini.common.utils.http.HttpClientUtil;
import com.mini.common.utils.http.ServletUtil;
import com.mini.common.utils.wx.WxTokenService;
import com.mini.common.utils.wx.model.BmWxAccessTokenDTO;
import com.mini.file.model.dto.SysFileDTO;
import com.mini.manager.service.BmPatriarchService;
import com.mini.manager.service.BmPullNewService;
import com.mini.pojo.entity.app.wx.BmWxPatriarch;
import com.mini.pojo.mapper.app.wx.BmWxStructMapper;
import com.mini.pojo.model.dto.org.BmPatriarchDTO;
import com.mini.pojo.model.dto.wx.BmWxCode2SessionDTO;
import com.mini.pojo.model.dto.wx.BmWxDTO;
import com.mini.pojo.model.request.wx.BmWxJsCodeRequest;
import com.mini.pojo.model.request.wx.BmWxLoginRequest;
import com.mini.pojo.model.vo.wx.BmWxCode2PhoneNumberVo;
import com.mini.pojo.model.vo.wx.BmWxCode2SessionVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author zhl
 * @create 2025/2/26 16:08
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmWxLoginBiz {

    private final BmWxService bmWxService;

    private final IAuthUserService authUserService;

    private final BmPatriarchService bmPatriarchService;

    private final BmUserPatriarchService bmUserPatriarchService;

    private final BmWxPatriarchService bmWxPatriarchService;

    private final ISysLoginOptService asyncLoginOptService;

    private final BmPullNewService bmPullNewService;

    private final BmRandomAvatarBiz bmRandomAvatarBiz;

    private final WxProperties wxProperties;

    private final WxTokenService wxTokenService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 微信登录前置 jsCode2Session
     */
    public BmWxCode2SessionVo jsCode2Session(BmWxJsCodeRequest request) {
        // 调用微信认证接口，获取 session_key 和 openid 等信息
        Map<String, String> dataMap = new HashMap<>();
        dataMap.put(WxConstant.PARAMS_APP_ID, wxProperties.getAppId());
        dataMap.put(WxConstant.PARAMS_SECRET, wxProperties.getSecret());
        dataMap.put(WxConstant.PARAMS_JS_CODE, request.getJsCode());
        dataMap.put(WxConstant.PARAMS_GRANT_TYPE, WxConstant.VALUE_GRANT_TYPE);

        String res = HttpClientUtil.doGet(WxConstant.WX_JS_CODE_URL, dataMap);

        BmWxCode2SessionDTO bmWxCode2SessionDTO = null;

        try {
            bmWxCode2SessionDTO = objectMapper.readValue(res, BmWxCode2SessionDTO.class);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "获取用户信息失败");
        }

        // 发生错误才会有值
        if (Objects.nonNull(bmWxCode2SessionDTO) && StringUtils.isNotBlank(bmWxCode2SessionDTO.getErrcode())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR,
                    "获取用户信息失败，errCode：" + bmWxCode2SessionDTO.getErrcode() + " errMsg：" + bmWxCode2SessionDTO.getErrmsg());
        }

        return BmWxStructMapper.INSTANCE.dto2Code2SessionVo(bmWxCode2SessionDTO);
    }

    /**
     * 小程序根据 jsCode 码获取用户手机号
     */
    public BmWxCode2PhoneNumberVo jsCode2PhoneNumber(BmWxJsCodeRequest request) {
        // 获取access_token
        BmWxAccessTokenDTO bmWxAccessTokenDTO = wxTokenService.getBmWxAccessTokenDTO(wxProperties.getAppId(), wxProperties.getSecret(), WxType.MINI);

        // 调用获取手机号接口
        Map<String, String> postDataMap = new HashMap<>();
        postDataMap.put(WxConstant.PARAMS_CODE, request.getJsCode());
        String reqJson;
        try {
            reqJson = objectMapper.writeValueAsString(postDataMap);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "获取手机号失败,第三方请求失败");
        }

        // 远程调用手机号
        String donePost = HttpClientUtil.doPostJson(WxConstant.WX_JS_CODE_PHONE_URL + bmWxAccessTokenDTO.getAccess_token(), reqJson);

        BmWxCode2PhoneNumberVo bmWxCode2PhoneNumberVo = null;
        try {
            bmWxCode2PhoneNumberVo = objectMapper.readValue(donePost, BmWxCode2PhoneNumberVo.class);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "获取用户手机号失败");
        }
        return bmWxCode2PhoneNumberVo;
    }

    /**
     * 微信登录
     */
    @Transactional(rollbackFor = Exception.class)
    public LoginModel login(BmWxLoginRequest request) {
        // 1.根据手机号查询微信用户数据
        BmWxDTO wxAccount = bmWxService.selectByPhoneNumber(request.getPhoneNumber());
        // 2.如果存在，进行登录操作
        if (Objects.nonNull(wxAccount)) {
            String phoneNumber = wxAccount.getPhoneNumber();
            AuthUserDTO authUserDTO = authUserService.getUserByUsernameAndUserType(phoneNumber, UserType.MINI);
            if (Objects.isNull(authUserDTO)) {
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前微信用户数据异常，禁止登录");
            }

            BmWxPatriarch bmWxPatriarch = bmWxPatriarchService.selectByWxId(wxAccount.getId());
            // 执行登录
            return getLoginModel(authUserDTO, bmWxPatriarch.getPatriarchId(), wxAccount.getOpenId());
        }

        // 处理默认头像
        if (Objects.isNull(request.getAvatarId()) || StringUtils.isBlank(request.getAvatarUrl())) {
            SysFileDTO randomAvatar = bmRandomAvatarBiz.getRandomAvatar();
            if (Objects.nonNull(randomAvatar)) {
                request.setAvatarId(randomAvatar.getId());
                request.setAvatarUrl(randomAvatar.getFileUrl());
            }
        }

        // 3.如果不存在，进行注册操作
        BmWxDTO bmWxDTO = BmWxStructMapper.INSTANCE.req2Dto(request);
        // 3.1.新增微信用户数据
        bmWxDTO = bmWxService.insert(bmWxDTO);

        // 3.2.新增家长数据与用户数据关联
        // 3.3 查询家长是否已经在管理端创建
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectByPhone(request.getPhoneNumber());
        if (Objects.isNull(bmPatriarchDTO)) {
            bmPatriarchDTO = bmPatriarchService.add(BmWxStructMapper.INSTANCE.patriarchReq2Dto(request));
        }
        AuthUserDTO userDTO = authUserService.insert(buildAuthUserDTO(request));
        bmUserPatriarchService.add(bmPatriarchDTO.getId(), userDTO.getId());

        // 3.3.新增微信用户与家长信息关联
        bmWxPatriarchService.add(bmPatriarchDTO.getId(), bmWxDTO.getId());

        // 3.4.查看用户是否有邀请码
        if (StringUtils.isNotBlank(request.getInvitationCode())) {
            BmPatriarchDTO invitationPatriarchDTO = bmPatriarchService.selectByInvitationCode(request.getInvitationCode());
            // 设置拉新绑定
            bmPullNewService.bindInvitation(invitationPatriarchDTO, bmPatriarchDTO, 0, "邀请链接拉新");
        }

        // 3.5.登录
        return getLoginModel(userDTO, bmPatriarchDTO.getId(), bmWxDTO.getOpenId());
    }

    /**
     * 执行登录 构建登录日志
     */
    private LoginModel getLoginModel(AuthUserDTO userDTO, Long patriarchId, String openId) {
        LoginUser loginUser = new LoginUser();
        loginUser.setPhoneNumber(userDTO.getPhone());
        loginUser.setUserId(userDTO.getId());
        loginUser.setPatriarchId(patriarchId);
        loginUser.setOpenId(openId);
        loginUser.setUsername(userDTO.getUsername());
        loginUser.setUserType(UserType.MINI);
        LoginUtils.loginByDevice(loginUser, UserType.MINI, Device.MINI_APP);
        // 构建登录日志
        buildOptLoginLog(userDTO);
        return LoginModel.builder().token(StpUtil.getTokenValue()).build();
    }

    /**
     * 构建用户新增数据
     */
    private AuthUserDTO buildAuthUserDTO(BmWxLoginRequest request) {
        String phone = String.valueOf(request.getPhoneNumber());
        AuthUserDTO authUserDTO = new AuthUserDTO();
        authUserDTO.setUsername(phone);
        // 默认为自己的手机号
        authUserDTO.setPassword(SmHutoolUtil.sm2EncryptBase64(phone));
        authUserDTO.setNickname(request.getWxName());
        authUserDTO.setSex(Gender.UNKNOWN);
        authUserDTO.setAvatarId(request.getAvatarId());
        authUserDTO.setAvatarUrl(request.getAvatarUrl());
        authUserDTO.setPhone(phone);
        authUserDTO.setUserType(UserType.MINI);
        return authUserDTO;
    }

    /**
     * 构建登录日志
     */
    private void buildOptLoginLog(AuthUserDTO authUserDTO) {
        SysLoginOptDTO dto = SysLoginOptDTO.builder().username(authUserDTO.getUsername())
                .request(ServletUtil.getRequest())
                .optType(LoginOptType.LOGIN)
                .status(YesOrNo.YES)
                .optMsg(LoginConstant.MINI_LOGIN_SUCCESS)
                .build();
        asyncLoginOptService.addLoginOptInfo(dto);
    }
}
