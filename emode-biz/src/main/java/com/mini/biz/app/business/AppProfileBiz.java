package com.mini.biz.app.business;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mini.app.service.BmWxPatriarchService;
import com.mini.app.service.BmWxService;
import com.mini.auth.model.dto.AuthUserDTO;
import com.mini.auth.service.IAuthUserService;
import com.mini.base.service.ISysConfigService;
import com.mini.common.config.properties.WxProperties;
import com.mini.common.constant.*;
import com.mini.common.enums.WxType;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.*;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.model.LoginUser;
import com.mini.common.utils.LoginUtils;
import com.mini.common.utils.http.HttpClientUtil;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.common.utils.webmvc.PageQuery;
import com.mini.common.utils.wx.WxMessageService;
import com.mini.common.utils.wx.WxPayService;
import com.mini.common.utils.wx.WxTokenService;
import com.mini.common.utils.wx.model.BmWxAccessTokenDTO;
import com.mini.manager.service.*;
import com.mini.pojo.entity.course.BmHandlerClassOrderRelation;
import com.mini.pojo.entity.course.BmStuClassGrade;
import com.mini.pojo.entity.org.BmPatStuRelation;
import com.mini.pojo.mapper.org.BmStuConsumeClassHourStructMapper;
import com.mini.pojo.mapper.org.BmStudentStructMapper;
import com.mini.pojo.model.dto.course.BmHandlerClassDTO;
import com.mini.pojo.model.dto.org.BmPatriarchDTO;
import com.mini.pojo.model.dto.org.BmStuConsumeClassHourDTO;
import com.mini.pojo.model.dto.org.BmStudentDTO;
import com.mini.pojo.model.dto.sale.BmOrderDTO;
import com.mini.pojo.model.dto.sale.BmProductDTO;
import com.mini.pojo.model.dto.wx.BmWxDTO;
import com.mini.pojo.model.edit.business.BmProfileEdit;
import com.mini.pojo.model.edit.org.BmStudentEdit;
import com.mini.pojo.model.query.business.BmOrderProfileQuery;
import com.mini.pojo.model.query.org.BmStuConsumeClassHourQuery;
import com.mini.pojo.model.request.business.BmOrderVerifyRequest;
import com.mini.pojo.model.request.wx.BmWxPrePayResponse;
import com.mini.pojo.model.vo.business.*;
import com.mini.pojo.model.vo.org.BmStuConsumeClassHourVo;
import com.mini.pojo.model.vo.wx.BmWxCode2PhoneNumberVo;
import com.mini.pojo.model.vo.wx.BmWxSchemeVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RKeys;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author zhl
 * @create 2025/3/18 16:14
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AppProfileBiz {

    private final BmStudentService bmStudentService;

    private final BmPatriarchService bmPatriarchService;

    private final BmOrderService bmOrderService;

    private final BmPatStuRelationService bmPatStuRelationService;

    private final BmStuClassHourService bmStuClassHourService;

    private final BmStuClassGradeService bmStuClassGradeService;

    private final BmHandlerClassService bmHandlerClassService;

    private final BmOrderItemService bmOrderItemService;

    private final WxPayService wxPayService;

    private final BmStuConsumeClassHourService bmStuConsumeClassHourService;

    private final BmHandlerClassOrderRelationService bmHandlerClassOrderRelationService;

    private final BmPullNewService bmPullNewService;

    private final BmWxService bmWxService;

    private final IAuthUserService authUserService;

    private final WxTokenService wxTokenService;

    private final WxMessageService wxMessageService;

    private final WxProperties wxProperties;

    private final ISysConfigService sysConfigService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 我的孩子
     */
    public List<BmPatriarchStuProfileInfo> getMyStuInfo() {
        Long patriarchId = LoginUtils.getLoginUser().getPatriarchId();
        return bmPatriarchService.patProfileStuInfo(patriarchId);
    }

    /**
     * 修改我的孩子信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateMyStuInfo(BmStudentEdit edit) {
        BmStudentDTO bmStudentDTO = BmStudentStructMapper.INSTANCE.edit2Dto(edit);
        bmStudentService.update(bmStudentDTO);
    }

    /**
     * 我的课程
     */
    public List<BmCourseProfileVo> getMyCourseInfo() {
        Long patriarchId = LoginUtils.getLoginUser().getPatriarchId();
        List<BmCourseProfileVo> bmCourseProfileVoList = bmPatriarchService.courseProfileInfo(patriarchId);
        for (BmCourseProfileVo bmCourseProfileVo : bmCourseProfileVoList) {
            String configKey = bmCourseProfileVo.getCourseType().getStringValue() + "_url";
            String val = sysConfigService.searchByKey(configKey);
            if (Objects.nonNull(val)) {
                bmCourseProfileVo.setClassFileUrl(val);
            }
        }
        return bmCourseProfileVoList;
    }

    /**
     * 我的订单
     */
    public List<BmOrderProfileVo> getMyOrderInfo(BmOrderProfileQuery query) {
        Long patriarchId = LoginUtils.getLoginUser().getPatriarchId();
        return bmPatriarchService.orderProfileInfo(query, patriarchId);
    }

    /**
     * 线上核销
     */
    @Transactional(rollbackFor = Exception.class)
    public void verifyOrder(BmOrderVerifyRequest request) {
        LocalDateTime localDateTime = LocalDateTime.now();
        LoginUser loginUser = LoginUtils.getLoginUser();
        Long patriarchId = loginUser.getPatriarchId();
        String openId = loginUser.getOpenId();

        // 校验订单数据
        BmOrderDTO bmOrderDTO = bmOrderService.selectById(request.getOrderId());
        if (Objects.isNull(bmOrderDTO) || !OrderStatus.HAVE_PAID.equals(bmOrderDTO.getOrderStatus())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前订单数据有误");
        }

        // 1.家长信息、学生信息是否存在
        // 家长信息（补单人）
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectById(patriarchId);
        if (Objects.isNull(bmPatriarchDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前家长信息不存在");
        }
        // 学生信息 （被核销人）
        BmStudentDTO bmStudentDTO = bmStudentService.selectById(request.getStudentId());
        if (Objects.isNull(bmStudentDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前学生信息不存在");
        }

        // 家长与学生关系是否存在
        checkPatStuRelation(bmPatriarchDTO, bmStudentDTO);

        List<BmProductDTO> productList = bmOrderItemService.getProductList(request.getOrderId());

        for (BmProductDTO bmProductDTO : productList) {
            // 2.处理学生课时，有相同类型的课，课时进行累加操作
            bmStuClassHourService.handlerStuClassHour(bmStudentDTO.getId(), bmProductDTO.getCourseType(),
                    StuClassHourConstant.ADD, bmProductDTO.getProductHour(), bmPatriarchDTO.getPatPhone());

            // 有对应的班级，直接进行新增此学生的课时信息
            BmStuClassGrade bmStuClassGrade = bmStuClassGradeService.selectByStuId(bmStudentDTO.getId(), bmProductDTO.getCourseType());
            // 查询是否有同类型的待分班数据，有进行累加
            BmHandlerClassDTO bmHandlerClassDTO1 = bmHandlerClassService.selectByStuId(bmStudentDTO.getId(), bmProductDTO.getCourseType(), bmProductDTO.getProductType());
            if (Objects.nonNull(bmStuClassGrade) || Objects.nonNull(bmHandlerClassDTO1)) {
                continue;
            }

            // 3.新增待分班数据
            BmHandlerClassDTO bmHandlerClassDTO = new BmHandlerClassDTO();
            bmHandlerClassDTO.setId(IDGenerator.next());
            bmHandlerClassDTO.setStuId(bmStudentDTO.getId());
            bmHandlerClassDTO.setStuName(bmStudentDTO.getStuName());
            bmHandlerClassDTO.setIntentionCurTime(request.getIntentionCurTime());
            bmHandlerClassDTO.setProductType(bmProductDTO.getProductType());
            bmHandlerClassDTO.setConsumeTime(LocalDateTime.now());
            bmHandlerClassDTO.setCurType(bmProductDTO.getCourseType());
            bmHandlerClassDTO.setHandlerClassStatus(HandlerClassStatus.TO_HANDLER_CLASS);

            bmHandlerClassService.add(bmHandlerClassDTO);

            // 新增订单与待分班关联关系
            BmHandlerClassOrderRelation orderRelation = new BmHandlerClassOrderRelation();
            orderRelation.setId(IDGenerator.next());
            orderRelation.setHandlerClassId(bmHandlerClassDTO.getId());
            orderRelation.setOrderType(OrderType.SIMPLE);
            orderRelation.setCurOrderId(request.getOrderId());
            orderRelation.setCurName(bmProductDTO.getProductName());
            orderRelation.setDelFlag(Delete.NO);

            bmHandlerClassOrderRelationService.save(orderRelation);
        }
        // 更新订单状态
        bmOrderDTO.setOrderStatus(OrderStatus.CONSUME_PAID);
        bmOrderDTO.setOrderConsume(bmPatriarchDTO.getPatPhone());
        bmOrderDTO.setOrderConsumedId(bmStudentDTO.getId());
        bmOrderDTO.setOrderConsumedName(bmStudentDTO.getStuName());
        bmOrderService.update(bmOrderDTO);

        // 订阅消息发布
        Map<String, Map<String, Object>> verifyData = wxMessageService.buildVerifyData(localDateTime, "启智编梦", bmOrderDTO.getId().toString(), bmOrderDTO.getOrderConsumedName(), bmOrderDTO.getConsumeNo());
        String jumpUrl = "/pages/checkDetail/checkDetail?id=" + bmOrderDTO.getId();
        wxMessageService.sendTemplateMessage(wxProperties.getAppId(), wxProperties.getSecret(), WxType.MINI, WxMessageService.VERIFY_TEMPLATE_ID, openId, jumpUrl, verifyData);
    }

    /**
     * 验证家长与学生关系是否存在
     */
    private void checkPatStuRelation(BmPatriarchDTO bmPatriarchDTO, BmStudentDTO bmStudentDTO) {
        LambdaQueryWrapper<BmPatStuRelation> wrapper = Wrappers.lambdaQuery(BmPatStuRelation.class);
        wrapper.eq(BmPatStuRelation::getPatriarchId, bmPatriarchDTO.getId())
                .eq(BmPatStuRelation::getStudentId, bmStudentDTO.getId())
                .eq(BmPatStuRelation::getDelFlag, Delete.NO)
                .last(LastSql.LIMIT_ONE);
        BmPatStuRelation bmPatStuRelation = bmPatStuRelationService.getOne(wrapper);

        if (Objects.isNull(bmPatStuRelation)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前家长与学生关系不存在");
        }
    }

    /**
     * 我的孩子课时消耗历史记录
     */
    public IPage<BmStuConsumeClassHourVo> stuClassHourHistory(BmStuConsumeClassHourQuery query) {
        IPage<BmStuConsumeClassHourDTO> page = bmStuConsumeClassHourService.page(query);
        return page.convert(BmStuConsumeClassHourStructMapper.INSTANCE::dto2Vo);
    }

    /**
     * 订单去支付
     */
    public BmWxPrePayResponse orderToPay(Long orderId) {
        BmOrderDTO bmOrderDTO = bmOrderService.selectById(orderId);

        // 不存在
        if (Objects.isNull(bmOrderDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前订单信息不存在");
        }

        // 过期 或 已支付
        if (!OrderStatus.TO_PAID.equals(bmOrderDTO.getOrderStatus())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前订单已处理");
        }

        String prepayId = bmOrderDTO.getPrepayId();

        Map<String, String> paySignMap = wxPayService.getPaySignMap(WxSignaturePayType.MINI, prepayId);
        log.info("微信支付回调prepayId:{},回执签名map：{}", prepayId, paySignMap);

        // 获取订单商品原价信息，此处 默认一个订单只有一条记录
        BmProductDTO bmProductDTO = bmOrderItemService.getProductDTO(bmOrderDTO.getId());

        // 加入延迟队列，此处使用redis过期策略模拟，十五分钟过期，集群情况禁止使用
        RKeys keys = RedisUtils.getClient().getKeys();
        long expireTime = keys.remainTimeToLive(RedisConstant.ORDER_EXPIRE_KEY + bmOrderDTO.getId());
        return BmWxPrePayResponse
                .builder()
                .orderId(bmOrderDTO.getId())
                .prepayId(prepayId)
                .sourcePrice(bmProductDTO.getProductPrice())  // 原价
                .reducedPrice(bmProductDTO.getProductReducedPrice()) // 优惠后价 划线价
                .drainagePrice(bmOrderDTO.getOrderReducedPrice()) // 拉新优惠金额
                .actualPrice(bmOrderDTO.getOrderPrice()) // 实际支付价格
                .expireTime((int) expireTime)
                .paySignMap(paySignMap)
                .build();
    }

    /**
     * 个人信息
     */
    public BmProfileInfoVo selfInfo() {
        LoginUser loginUser = LoginUtils.getLoginUser();
        Long patriarchId = loginUser.getPatriarchId();
        return bmPatriarchService.selectWxById(patriarchId);
    }

    /**
     * 订阅消息 授权
     */
    @Transactional(rollbackFor = Exception.class)
    public void subscribeMessage() {
        Long patriarchId = LoginUtils.getLoginUser().getPatriarchId();
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectById(patriarchId);
        bmPatriarchDTO.setSubscribeMessage(YesOrNo.YES);
        bmPatriarchService.update(bmPatriarchDTO);
    }

    /**
     * 更新个人信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSelfInfo(BmProfileEdit edit) {
        Long patriarchId = edit.getPatriarchId();
        // 更新家长信息
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectById(patriarchId);

        // 基础校验
        if (Objects.isNull(bmPatriarchDTO) || StringUtils.isBlank(bmPatriarchDTO.getPatPhone())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前家长信息不存在");
        }

        bmPatriarchDTO.setPatAvatarId(edit.getAvatarId());
        bmPatriarchDTO.setPatAvatarUrl(edit.getAvatarUrl());
        bmPatriarchDTO.setPatName(edit.getWxName());
        bmPatriarchService.update(bmPatriarchDTO);
        // 更新微信用户信息
        BmWxDTO bmWxDTO = bmWxService.selectByPhoneNumber(bmPatriarchDTO.getPatPhone());
        bmWxDTO.setAvatarId(edit.getAvatarId());
        bmWxDTO.setAvatarUrl(edit.getAvatarUrl());
        bmWxDTO.setWxName(edit.getWxName());
        bmWxService.update(bmWxDTO);
        // 更新系统用户信息
        AuthUserDTO authUserDTO = authUserService.getUserByUsernameAndUserType(bmPatriarchDTO.getPatPhone(), UserType.MINI);
        authUserDTO.setAvatarId(edit.getAvatarId());
        authUserDTO.setAvatarUrl(edit.getAvatarUrl());
        authUserDTO.setNickname(edit.getWxName());
        authUserService.update(authUserDTO);
    }

    /**
     * 核销详情
     */
    public BmOrderVerifyDetailVo verifyDetail(Long orderId) {
        BmOrderVerifyDetailVo bmOrderVerifyDetailVo = bmOrderService.selectOrderVerifyDetail(orderId);

        // 小程序购买订单未查询到，查询补单数据表
        if (Objects.isNull(bmOrderVerifyDetailVo)) {
            bmOrderVerifyDetailVo = bmOrderService.selectPatchOrderVerifyDetail(orderId);
        }
        // 部分写死的数据
        bmOrderVerifyDetailVo.setOrgName("启智编梦");
        bmOrderVerifyDetailVo.setBusinessTime("09:00-18:00");
        bmOrderVerifyDetailVo.setOrgAddress("江苏省徐州市睢宁县");
        return bmOrderVerifyDetailVo;
    }

    /**
     * 拉新链接
     */
    public BmWxSchemeVo pullNewScheme(MiniAppVersion miniAppVersion) {
        BmWxAccessTokenDTO bmWxAccessTokenDTO = wxTokenService.getBmWxAccessTokenDTO(wxProperties.getAppId(), wxProperties.getSecret(), WxType.MINI);

        // 获取邀请码
        Long patriarchId = LoginUtils.getLoginUser().getPatriarchId();
        if (Objects.isNull(patriarchId)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前家长信息不存在");
        }
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectById(patriarchId);
        String invitationCode = bmPatriarchDTO.getInvitationCode();

        // 调用Scheme码值
        Map<String, Object> postDataMap = new HashMap<>();
        Map<String, String> jumpWxa = new HashMap<>();
        jumpWxa.put(WxConstant.JUMP_WXA_PATH, "");
        jumpWxa.put(WxConstant.JUMP_WXA_QUERY, "invitationCode=" + invitationCode);
        jumpWxa.put(WxConstant.JUMP_WXA_ENV_VERSION, miniAppVersion.getStringValue());
        postDataMap.put(WxConstant.JUMP_WXA, jumpWxa);

        // 默认失效间隔30天
        postDataMap.put(WxConstant.EXPIRE_TYPE, WxConstant.EXPIRE_TYPE_VALUE);
        postDataMap.put(WxConstant.EXPIRE_INTERVAL, WxConstant.EXPIRE_INTERVAL_VALUE);

        // 封装请求信息
        String reqJson;
        try {
            reqJson = objectMapper.writeValueAsString(postDataMap);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "获取Scheme失败,第三方请求失败");
        }

        // 远程调用手机号
        String donePost = HttpClientUtil.doPostJson(WxConstant.WX_SCHEME_URL + bmWxAccessTokenDTO.getAccess_token(), reqJson);

        BmWxSchemeVo bmWxSchemeVo = null;
        try {
            bmWxSchemeVo = objectMapper.readValue(donePost, BmWxSchemeVo.class);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "获取Scheme失败");
        }
        String schemeUrl = "启智编梦微信官方小程序邀请链接：" + bmWxSchemeVo.getOpenlink();
        bmWxSchemeVo.setSchemeUrl(schemeUrl);
        return bmWxSchemeVo;

    }

    /**
     * 拉新列表
     */
    public BmPullNewSelfVo pullNewPage(PageQuery query) {
        Long patriarchId = LoginUtils.getLoginUser().getPatriarchId();
        BmPullNewSelfVo bmPullNewSelfVo = new BmPullNewSelfVo(patriarchId, 0, 0);

        // 总量信息
        BmPullNewSelfVo pullNewTotal = bmPullNewService.pullNewTotal(patriarchId);
        if (Objects.nonNull(pullNewTotal)) {
            bmPullNewSelfVo.setTotalPullAmount(pullNewTotal.getTotalPullAmount());
            bmPullNewSelfVo.setTotalPullNum(pullNewTotal.getTotalPullNum());
        }

        bmPullNewSelfVo.setBmPullNewSelfItemVoList(bmPullNewService.pullNewPage(patriarchId, query));
        return bmPullNewSelfVo;
    }

}
