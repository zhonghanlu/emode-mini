package com.mini.biz.app.business;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mini.base.mapperstruct.SysNoticeStructMapper;
import com.mini.base.model.dto.SysNoticeDTO;
import com.mini.base.model.vo.SysNoticeVo;
import com.mini.base.service.ISysNoticeService;
import com.mini.biz.common.BmCommonBiz;
import com.mini.biz.common.BmRandomAvatarBiz;
import com.mini.common.config.properties.WxProperties;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.RedisConstant;
import com.mini.common.constant.WxConstant;
import com.mini.common.enums.WxType;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.PosterType;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.LoginUtils;
import com.mini.common.utils.http.HttpClientUtil;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.common.utils.thread.ThreadPoolUtils;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.common.utils.wx.WxTokenService;
import com.mini.common.utils.wx.model.BmWxAccessTokenDTO;
import com.mini.file.model.dto.SysFileDTO;
import com.mini.manager.service.*;
import com.mini.pojo.entity.org.BmPatStuRelation;
import com.mini.pojo.entity.org.BmStudentConstant;
import com.mini.pojo.mapper.operate.BmPosterStructMapper;
import com.mini.pojo.mapper.org.BmStudentStructMapper;
import com.mini.pojo.model.dto.operate.BmPosterDTO;
import com.mini.pojo.model.dto.org.BmPatriarchDTO;
import com.mini.pojo.model.dto.org.BmStudentDTO;
import com.mini.pojo.model.request.business.BmPatAddStuRequest;
import com.mini.pojo.model.vo.business.BmPatriarchStuInfoVo;
import com.mini.pojo.model.vo.business.BmTechMapVo;
import com.mini.pojo.model.vo.operate.BmPosterVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.*;

/**
 * @author zhl
 * @create 2025/3/18 14:56
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AppHomeBiz {

    private final BmPosterService bmPosterService;

    private final BmStudentService bmStudentService;

    private final ISysNoticeService sysNoticeService;

    private final BmPatriarchService bmPatriarchService;

    private final BmPatStuRelationService bmPatStuRelationService;

    private final BmStudentConstantService bmStudentConstantService;

    private final BmCommonBiz bmCommonBiz;

    private final BmRandomAvatarBiz bmRandomAvatarBiz;

    private final WxTokenService wxTokenService;

    private final WxProperties wxProperties;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 首页轮播
     */
    public List<BmPosterVo> homePoster() {
        List<BmPosterDTO> bmPosterDTOList = bmPosterService.getDefaultPoster(PosterType.MINI_HOME_PAGE, 4);
        return BmPosterStructMapper.INSTANCE.dtoList2VoList(bmPosterDTOList);
    }

    /**
     * 弹窗轮播
     */
    public List<BmPosterVo> upWindowPoster() {
        List<BmPosterDTO> bmPosterDTOList = bmPosterService.getDefaultPoster(PosterType.UP_WINDOW, 4);
        return BmPosterStructMapper.INSTANCE.dtoList2VoList(bmPosterDTOList);
    }

    /**
     * 最近一条消息
     */
    public SysNoticeVo homeNotice() {
        SysNoticeDTO sysNoticeDTO = sysNoticeService.selectLastBroadcastNotice();
        return SysNoticeStructMapper.INSTANCE.dto2vo(sysNoticeDTO);
    }

    /**
     * 添加我的孩子
     */
    @Transactional(rollbackFor = Exception.class)
    public void addMyChild(BmPatAddStuRequest request) {
        // 新增学生数据
        BmStudentDTO bmStudentDTO = BmStudentStructMapper.INSTANCE.reqRelation2Dto(request);

        BmStudentConstant schoolInfo = bmStudentConstantService.selectBySchoolId(request.getStuCurSchoolId());
        if (Objects.isNull(schoolInfo)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前学校信息不存在");
        }

        BmStudentConstant gradeInfo = bmStudentConstantService.selectByGradeId(request.getStuCurGradeId());
        if (Objects.isNull(gradeInfo)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前年级信息不存在");
        }

        // 处理默认头像问题
        if (Objects.isNull(bmStudentDTO.getStuAvatarId()) || StringUtils.isBlank(bmStudentDTO.getStuAvatarUrl())) {
            SysFileDTO randomAvatar = bmRandomAvatarBiz.getRandomAvatar();
            if (Objects.nonNull(randomAvatar)) {
                bmStudentDTO.setStuAvatarId(randomAvatar.getId());
                bmStudentDTO.setStuAvatarUrl(randomAvatar.getFileUrl());
            }
        }

        long stuId = IDGenerator.next();
        bmStudentDTO.setId(stuId);
        bmStudentDTO.setStuCurSchool(schoolInfo.getConstantKey());
        bmStudentDTO.setStuCurGrade(gradeInfo.getConstantKey());
        BmStudentDTO studentDTO = bmStudentService.add(bmStudentDTO);
        // 创建当前人与学生数据关联
        Long patriarchId = LoginUtils.getLoginUser().getPatriarchId();
        BmPatriarchDTO bmPatriarchDTO = bmPatriarchService.selectById(patriarchId);

        BmPatStuRelation relation = new BmPatStuRelation();
        relation.setId(IDGenerator.next());
        relation.setPatriarchId(patriarchId);
        relation.setPatriarchName(bmPatriarchDTO.getPatName());
        relation.setStudentId(studentDTO.getId());
        relation.setStudentName(studentDTO.getStuName());
        relation.setDelFlag(Delete.NO);

        boolean b = bmPatStuRelationService.save(relation);
        if (b) {
            // 使用事务同步器确保事务提交后再执行异步任务
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    ThreadPoolUtils.execute(() -> {
                        try {
                            bmCommonBiz.genderStuOjAccount(stuId);
                        } catch (Exception e) {
                            log.error("异步创建学生OJ账户失败，学生ID: {}", stuId, e);
                        }
                    });
                }
            });
        } else {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增学生家长关联关系失败");
        }
    }

    /**
     * 我的孩子信息
     */
    public List<BmPatriarchStuInfoVo> myChildInfo() {
        Long patriarchId = LoginUtils.getLoginUser().getPatriarchId();
        return bmPatriarchService.selectMyChildInfo(patriarchId);
    }

    /**
     * 科技图谱
     */
    public List<BmTechMapVo> techMap() {
        String wxQuotaLimitKey = RedisConstant.WX_QUOTA_LIMIT + RedisConstant.FREEPUBLISH_BATCHGET;
        List<BmTechMapVo> bmTechMapVoList = RedisUtils.getCacheObject(wxQuotaLimitKey);
        // 缓存命中直接返回
        if (Objects.nonNull(bmTechMapVoList) && CollectionUtils.isNotEmpty(bmTechMapVoList)) {
            return bmTechMapVoList;
        }

        // 获取access_token
        BmWxAccessTokenDTO bmWxAccessTokenDTO = wxTokenService.getBmWxAccessTokenDTO(wxProperties.getGzhAppId(), wxProperties.getGzhAppSecret(), WxType.GZH);

        // 调用获取手机号接口
        Map<String, Integer> postDataMap = new HashMap<>();
        postDataMap.put(WxConstant.GZH_PARAMS_OFFSET, 0); // 从第0条开始
        postDataMap.put(WxConstant.GZH_PARAMS_COUNT, 10); // 检索10条
        postDataMap.put(WxConstant.GZH_PARAMS_NO_CONTENT, 1); // 不返回内容

        String reqJson;
        try {
            reqJson = objectMapper.writeValueAsString(postDataMap);
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "封装json数据失败");
        }

        // 远程获取公众号文章数据
        String donePost = HttpClientUtil.doPostJson(WxConstant.GZH_ARTICLE_LIST_URL + bmWxAccessTokenDTO.getAccess_token(), reqJson);
        log.info("获取公众号文章数据：{}", donePost);

        try {
            // 初始化集合
            bmTechMapVoList = new ArrayList<>();
            JsonNode rootNode = objectMapper.readTree(donePost);
            JsonNode itemsNode = rootNode.get("item");
            for (JsonNode itemNode : itemsNode) {
                JsonNode content = itemNode.get("content");
                JsonNode newsItemsNode = content.get("news_item");
                for (JsonNode newsItemNode : newsItemsNode) {
                    BmTechMapVo vo = new BmTechMapVo();

                    // 文章标题
                    vo.setArticleId(itemNode.get("article_id").asText());
                    // 文章核心内容
                    vo.setTitle(newsItemNode.get("title").asText());
                    vo.setAuthor(newsItemNode.get("author").asText());
                    vo.setDigest(newsItemNode.get("digest").asText());
                    vo.setUrl(newsItemNode.get("url").asText());
                    vo.setThumbUrl(newsItemNode.get("thumb_url").asText());
                    // 文章创建时间
                    vo.setCreateTime(content.get("create_time").asLong());

                    bmTechMapVoList.add(vo);
                }
            }
            // 缓存数据 时效一天
            RedisUtils.setCacheObject(wxQuotaLimitKey, bmTechMapVoList, Duration.ofDays(1));
        } catch (JsonProcessingException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "解析文章数据失败" + e.getMessage());
        }
        return bmTechMapVoList;
    }
}
