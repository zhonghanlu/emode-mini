package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.config.properties.SmsProperties;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.constant.StuClassHourConstant;
import com.mini.common.enums.str.CourseType;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.DecimalUtil;
import com.mini.common.utils.mybatis.CommonMybatisUtil;
import com.mini.common.utils.sms.SmsUtil;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.mapper.BmStuClassHourMapper;
import com.mini.manager.mapper.BmStuConsumeClassHourMapper;
import com.mini.manager.mapper.BmStudentMapper;
import com.mini.manager.service.BmStuClassHourService;
import com.mini.pojo.entity.org.BmStuClassHour;
import com.mini.pojo.entity.org.BmStudent;
import com.mini.pojo.model.query.operate.BmClassHourReportQuery;
import com.mini.pojo.model.vo.operate.BmClassHourReportDetailVo;
import com.mini.pojo.model.vo.operate.BmHomeCountVo;
import com.mini.pojo.model.vo.org.BmPatriarchVo;
import com.mini.pojo.model.vo.org.BmStudentPatInfoVo;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 学生与课时关系 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2024-12-12
 */
@Service
@RequiredArgsConstructor
public class BmStuClassHourServiceImpl extends ServiceImpl<BmStuClassHourMapper, BmStuClassHour> implements BmStuClassHourService {

    private final BmStuClassHourMapper bmStuClassHourMapper;

    private final BmStuConsumeClassHourMapper bmStuConsumeClassHourMapper;

    private final BmStudentMapper bmStudentMapper;

    private final SmsUtil smsUtil;

    private final SmsProperties smsProperties;

    @Override
    public Map<CourseType, Long> getAllTypeClassHour(long stuId) {

        LambdaQueryWrapper<BmStuClassHour> wrapper = Wrappers.lambdaQuery(BmStuClassHour.class);
        wrapper.eq(BmStuClassHour::getStuId, stuId);

        List<BmStuClassHour> bmStuClassHourList = bmStuClassHourMapper.selectList(wrapper);

        return bmStuClassHourList.stream()
                .collect(Collectors.groupingBy(BmStuClassHour::getClassHourType,
                        Collectors.summingLong(BmStuClassHour::getClassHour)));
    }

    @Override
    public BmStuClassHour getTypeClassHour(long stuId, CourseType courseType) {
        LambdaQueryWrapper<BmStuClassHour> wrapper = Wrappers.lambdaQuery(BmStuClassHour.class);
        wrapper.eq(BmStuClassHour::getStuId, stuId).eq(BmStuClassHour::getClassHourType, courseType).last(LastSql.LIMIT_ONE);
        return bmStuClassHourMapper.selectOne(wrapper);
    }

    /**
     * @param stuId      学生 id
     * @param courseType 课程类型
     * @param optType    操作类型 增加 减少
     * @param classHour  操作课时
     * @param phone      通知家长课时信息
     */
    @Override
    public Long handlerStuClassHour(long stuId, CourseType courseType, Integer optType, long classHour, String phone) {
        // 学生信息
        BmStudent bmStudent = CommonMybatisUtil.getById(stuId, bmStudentMapper);
        // 家长信息
        BmStudentPatInfoVo bmStudentPatInfoVo = bmStudentMapper.searchPatriarchInfo(stuId);
        BmPatriarchVo bmPatriarch = bmStudentPatInfoVo.getBmPatriarchVo();

        BmStuClassHour typeClassHour = getTypeClassHour(stuId, courseType);

        // 如果课时类型不存在，进行新增操作
        if (Objects.isNull(typeClassHour)) {
            // 当前课时类型不存在不允许进行减少操作
            if (StuClassHourConstant.SUBTRACT.equals(optType)) {
                throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前课时类型对应课时不存在不可做减少操作");
            }
            // 新增课时处理
            BmStuClassHour bmStuClassHour = addStuClassHour(stuId, courseType, classHour, bmStudent);

            // 核销短信通知
            smsVerify(courseType, phone, bmPatriarch, bmStudent, classHour);
            return bmStuClassHour.getId();
        }

        // 修改操作
        Long targetClassHour = typeClassHour.getClassHour();
        if (StuClassHourConstant.SUBTRACT.equals(optType)) {
            // 课时进行减少操作
            targetClassHour = DecimalUtil.sub(targetClassHour, classHour);
            // 减少之后小于最大承受负课时
            if (targetClassHour < StuClassHourConstant.WARNING_CLASS_HOUR ||
                    targetClassHour < StuClassHourConstant.LOSE_CLASS_HOUR) {
                // 预警短信通知
                smsWaring(courseType, phone, bmPatriarch, bmStudent, targetClassHour);
            }

            // 正常消耗课时短信通知
            smsConsume(classHour, phone, bmPatriarch, bmStudent, targetClassHour);
        }
        if (StuClassHourConstant.ADD.equals(optType)) {
            // 课时进行增加操作
            targetClassHour = DecimalUtil.add(targetClassHour, classHour);

            // 核销短信通知
            smsVerify(courseType, phone, bmPatriarch, bmStudent, targetClassHour);
        }
        typeClassHour.setClassHour(targetClassHour);
        bmStuClassHourMapper.updateById(typeClassHour);
        return typeClassHour.getId();
    }

    @Override
    public BmHomeCountVo classHourCount() {
        int sumClassHour = bmStuClassHourMapper.classHourCount();
        int sumConsumeClassHour = bmStuConsumeClassHourMapper.consumeClassHour();
        BmHomeCountVo homeCountVo = new BmHomeCountVo();
        homeCountVo.setClassHour(sumClassHour + sumConsumeClassHour);
        homeCountVo.setClassHourConsume(sumConsumeClassHour);
        return homeCountVo;
    }

    @Override
    public IPage<BmClassHourReportDetailVo> classHourPageForReport(BmClassHourReportQuery query) {
        return bmStuClassHourMapper.classHourPageForReport(query, query.build());
    }

    /**
     * 课时核销短信通知
     *
     * @param courseType      课程类型
     * @param phone           手机号
     * @param bmPatriarch     家长信息
     * @param bmStudent       学生信息
     * @param targetClassHour 剩余课时
     */
    private void smsVerify(CourseType courseType, String phone, BmPatriarchVo bmPatriarch, BmStudent bmStudent, Long targetClassHour) {
        // 尊敬的${patriarchName}，您为${stuName}核销了一份课时。 ${curType}课程，剩余课时：${classHour}
        Map<String, String> templateParam = new HashMap<>();
        templateParam.put("patriarchName", bmPatriarch.getPatName().replace(" ", ""));
        templateParam.put("stuName", bmStudent.getStuName().replace(" ", ""));
        templateParam.put("curType", courseType.getStringValue());
        templateParam.put("classHour", String.valueOf(targetClassHour / 10000));
        smsUtil.sendSms(phone, smsProperties.getSignName(), smsProperties.getTemplateCodeVerify(), templateParam);
    }

    /**
     * 课时消耗短信通知
     *
     * @param classHour       消耗课时
     * @param phone           手机号
     * @param bmPatriarch     家长信息
     * @param bmStudent       学生信息
     * @param targetClassHour 剩余课时
     */
    private void smsConsume(long classHour, String phone, BmPatriarchVo bmPatriarch, BmStudent bmStudent, Long targetClassHour) {
        // 尊敬的${patriarchName}，您的孩子：${stuName}。 当前课程上课已结束，消耗课时：${consumeHour} 剩余课时：${classHour}
        Map<String, String> templateParam = new HashMap<>();
        templateParam.put("patriarchName", bmPatriarch.getPatName().replace(" ", ""));
        templateParam.put("stuName", bmStudent.getStuName().replace(" ", ""));
        templateParam.put("consumeHour", String.valueOf(classHour / 10000));
        templateParam.put("classHour", String.valueOf(targetClassHour / 10000));
        smsUtil.sendSms(phone, smsProperties.getSignName(), smsProperties.getTemplateCodeConsume(), templateParam);
    }

    /**
     * 课时预警短信通知
     *
     * @param courseType      课程类型
     * @param phone           手机号
     * @param bmPatriarch     家长信息
     * @param bmStudent       学生信息
     * @param targetClassHour 剩余课时
     */
    private void smsWaring(CourseType courseType, String phone, BmPatriarchVo bmPatriarch, BmStudent bmStudent, Long targetClassHour) {
        // 尊敬的${patriarchName}，您的孩子：${stuName}。当前${curType}课程，剩余课时：${classHour}。 课时不足，请及时联系校区购买课时。
        Map<String, String> templateParam = new HashMap<>();
        templateParam.put("patriarchName", bmPatriarch.getPatName().replace(" ", ""));
        templateParam.put("stuName", bmStudent.getStuName().replace(" ", ""));
        templateParam.put("curType", courseType.getStringValue());
        templateParam.put("classHour", String.valueOf(targetClassHour / 10000));
        smsUtil.sendSms(phone, smsProperties.getSignName(), smsProperties.getTemplateCodeWarning(), templateParam);
    }

    /**
     * 新增课时
     *
     * @param stuId      学生 id
     * @param courseType 课程类型
     * @param classHour  课时
     * @param bmStudent  学生信息
     * @return 学生课时信息
     */
    @NotNull
    private BmStuClassHour addStuClassHour(long stuId, CourseType courseType, long classHour, BmStudent bmStudent) {
        // 新增课时操作
        BmStuClassHour bmStuClassHour = new BmStuClassHour();
        bmStuClassHour.setId(IDGenerator.next());
        bmStuClassHour.setClassHourType(courseType);
        bmStuClassHour.setClassHour(classHour);
        bmStuClassHour.setStuId(stuId);
        bmStuClassHour.setStuName(bmStudent.getStuName());
        int b = bmStuClassHourMapper.insert(bmStuClassHour);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增课时失败");
        }
        return bmStuClassHour;
    }
}
