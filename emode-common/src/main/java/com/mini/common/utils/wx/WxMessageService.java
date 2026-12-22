package com.mini.common.utils.wx;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mini.common.constant.WxConstant;
import com.mini.common.enums.WxType;
import com.mini.common.utils.date.DateUtil;
import com.mini.common.utils.http.HttpClientUtil;
import com.mini.common.utils.wx.model.BmWxAccessTokenDTO;
import com.mini.common.utils.wx.model.WxMessageDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author zhl
 * @create 2025/12/15 11:25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WxMessageService {

    private final WxTokenService wxTokenService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String ERR_CODE = "errcode";

    private static final String ERR_MSG = "errmsg";

    /**
     * 核销通知模板ID
     */
    public static final String VERIFY_TEMPLATE_ID = "iXZ5ENZT8Xb1fUcc4JODWsmcRgbJ1nDMF5-V70Yp0u8";

    /**
     * 上课日常通知模板ID
     */
    public static final String UP_LESSON_TEMPLATE_ID = "lGOkvnJa7xdtKJ4IIXbD1k7rlLw6pFT1nmOFXsODM4o";

    /**
     * 留言通知模板ID 通常适用于欠费通知
     */
    public static final String NOTE_TEMPLATE_ID = "kE_O5OGUZfpgzNJPLVGOtgUOh1diVq0vIgIurG6982U";

    /**
     * 发送模板消息
     *
     * @param appId      appId
     * @param secret     secret
     * @param wxType     微信类型
     * @param templateId 模板ID
     * @param openId     接收者（用户）的 openid
     * @param url        点击消息卡片后的跳转页面
     * @param data       模板数据
     */
    public void sendTemplateMessage(String appId, String secret, WxType wxType, String templateId, String openId, String url, Map<String, Map<String, Object>> data) {
        BmWxAccessTokenDTO bmWxAccessTokenDTO = wxTokenService.getBmWxAccessTokenDTO(appId, secret, wxType);
        String accessToken = bmWxAccessTokenDTO.getAccess_token();

        WxMessageDTO wxMessageDTO = WxMessageDTO.builder()
                .template_id(templateId)
                .touser(openId)
                .page(url)
                .data(data)
                .miniprogram_state("formal")
                .lang("zh_CN")
                .build();

        try {
            String reqJson = objectMapper.writeValueAsString(wxMessageDTO);
            String res = HttpClientUtil.doPostJson(WxConstant.WX_SEND_TEMPLATE_MESSAGE_URL + accessToken, reqJson);
            Map<String, Object> resMap = objectMapper.readValue(res, Map.class);

            if (Objects.isNull(resMap) || !"0".equals(resMap.get(ERR_CODE).toString())) {
                log.error("发送模板消息失败,错误码：{}，错误信息：{}", resMap.get(ERR_CODE), resMap.get(ERR_MSG));
                return;
            }
            log.info("发送模板消息成功,回执码：{}，回执信息：{}", resMap.get(ERR_CODE), resMap.get(ERR_MSG));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 构建模板数据
     * 核销时间
     * {{date5.DATA}}
     * <p>
     * 商家名称
     * {{thing11.DATA}}
     * <p>
     * 订单编号
     * {{character_string12.DATA}}
     * <p>
     * 姓名
     * {{thing16.DATA}}
     * <p>
     * 核销码
     * {{character_string15.DATA}}
     *
     * @param verifyTime   核销时间
     * @param merchantName 商家名称
     * @param orderId      订单编号
     * @param name         姓名
     * @param verifyCode   核销码
     * @return data 数据
     */
    public Map<String, Map<String, Object>> buildVerifyData(LocalDateTime verifyTime, String merchantName, String orderId, String name, String verifyCode) {
        Map<String, Map<String, Object>> data = new HashMap<>();

        Map<String, Object> date5 = new HashMap<>();
        date5.put("value", verifyTime.format(DateUtil.DATE_TIME_FORMATTER));
        data.put("date5", date5);

        Map<String, Object> thing11 = new HashMap<>();
        thing11.put("value", merchantName);
        data.put("thing11", thing11);

        Map<String, Object> character_string12 = new HashMap<>();
        character_string12.put("value", orderId);
        data.put("character_string12", character_string12);


        Map<String, Object> thing16 = new HashMap<>();
        thing16.put("value", name);
        data.put("thing16", thing16);

        Map<String, Object> character_string15 = new HashMap<>();
        character_string15.put("value", verifyCode);
        data.put("character_string15", character_string15);
        return data;
    }

    /**
     * 日期
     * {{time12.DATA}}
     * <p>
     * 培训项目名称
     * {{thing18.DATA}}
     * <p>
     * 上课时间
     * {{time19.DATA}}
     * <p>
     * 上课地点
     * {{thing20.DATA}}
     *
     * @param upLessonTime       日期 年月日
     * @param courseName         课程名称
     * @param upLessonDetailTime 上课详细时间
     * @param coursePlace        上课地点
     * @return data 数据
     */
    public String buildUpLessonData(LocalDateTime upLessonTime, String courseName, LocalDateTime upLessonDetailTime, String coursePlace) {
        Map<String, Object> data = new HashMap<>();
        data.put("time12", upLessonTime.format(DateUtil.DATE_TIME_FORMATTER));
        data.put("thing18", courseName);
        data.put("time19", upLessonDetailTime.format(DateUtil.DATE_TIME_FORMATTER));
        data.put("thing20", coursePlace);
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 留言人
     * {{name1.DATA}}
     * <p>
     * 留言时间
     * {{time2.DATA}}
     * <p>
     * 留言内容
     * {{thing3.DATA}}
     *
     * @param noteName    留言人
     * @param noteTime    留言时间
     * @param noteContent 留言内容
     * @return data 数据
     */
    public String buildNoteData(String noteName, LocalDateTime noteTime, String noteContent) {
        Map<String, Object> data = new HashMap<>();
        data.put("name1", noteName);
        data.put("time2", noteTime.format(DateUtil.DATE_TIME_FORMATTER));
        data.put("thing3", noteContent);
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
