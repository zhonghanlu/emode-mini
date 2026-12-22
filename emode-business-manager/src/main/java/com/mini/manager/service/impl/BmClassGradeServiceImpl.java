package com.mini.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.ClassGradeStatus;
import com.mini.common.enums.str.IntentionCurTime;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.JsonUtils;
import com.mini.common.utils.mybatis.CommonMybatisUtil;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.mapper.BmClassGradeMapper;
import com.mini.manager.mapper.BmClassroomMapper;
import com.mini.manager.mapper.BmStuClassGradeMapper;
import com.mini.manager.mapper.BmTeacherMapper;
import com.mini.manager.service.BmClassGradeService;
import com.mini.pojo.entity.course.BmClassGrade;
import com.mini.pojo.entity.course.BmStuClassGrade;
import com.mini.pojo.entity.org.BmClassroom;
import com.mini.pojo.entity.org.BmTeacher;
import com.mini.pojo.mapper.course.BmClassGradeStructMapper;
import com.mini.pojo.model.dto.course.BmClassGradeDTO;
import com.mini.pojo.model.query.course.BmClassGradeQuery;
import com.mini.pojo.model.vo.course.BmClassGradeStuVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 班级数据表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2024-11-19
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BmClassGradeServiceImpl extends ServiceImpl<BmClassGradeMapper, BmClassGrade> implements BmClassGradeService {

    private final BmClassGradeMapper bmClassGradeMapper;

    private final BmTeacherMapper bmTeacherMapper;

    private final BmClassroomMapper bmClassroomMapper;

    private final BmStuClassGradeMapper bmStuClassGradeMapper;

    @Override
    public BmClassGradeDTO add(BmClassGradeDTO dto) {
        BmClassGrade bmClassGrade = BmClassGradeStructMapper.INSTANCE.dto2Entity(dto);

        // 校验名字是否重复，教室与教师是否存在
        checkExistParams(bmClassGrade);

        if (Objects.isNull(bmClassGrade.getId())) {
            bmClassGrade.setId(IDGenerator.next());
        }
        bmClassGrade.setClassGradeStatus(ClassGradeStatus.NORMAL);
        bmClassGrade.setDelFlag(Delete.NO);

        // 处理寒暑假特殊枚举值
        handlerSpecialIntention(dto, bmClassGrade);

        int b2 = bmClassGradeMapper.insert(bmClassGrade);

        if (b2 <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }

        return BmClassGradeStructMapper.INSTANCE.entity2Dto(bmClassGrade);
    }

    @Override
    public void batchAdd(List<BmClassGradeDTO> dtoList) {
        List<BmClassGrade> bmClassGradeList = BmClassGradeStructMapper.INSTANCE.dtoList2EntityList(dtoList);
        bmClassGradeList.forEach(bmClassGrade -> {
            checkExistParams(bmClassGrade);
            if (Objects.isNull(bmClassGrade.getId())) {
                bmClassGrade.setId(IDGenerator.next());
            }
            bmClassGrade.setDelFlag(Delete.NO);
        });

        boolean b = saveBatch(bmClassGradeList);

        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "批量新增失败");
        }
    }

    @Override
    public void del(long id) {
        if (id <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "参数异常，id：" + id);
        }

        BmClassGrade bmClassGrade = CommonMybatisUtil.getById(id, bmClassGradeMapper);

        if (Objects.isNull(bmClassGrade)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前待删除数据不存在");
        }

        bmClassGrade.setDelFlag(Delete.YES);
        int b = bmClassGradeMapper.updateById(bmClassGrade);

        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public void update(BmClassGradeDTO dto) {
        // 校验数据是否存在
        boolean b = CommonMybatisUtil.isExistById(dto.getId(), bmClassGradeMapper);

        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前待修改数据不存在");
        }

        BmClassGrade bmClassGrade = BmClassGradeStructMapper.INSTANCE.dto2Entity(dto);

        // 处理寒暑假特殊枚举值
        handlerSpecialIntention(dto, bmClassGrade);

        // 校验名字是否重复，教室与教师是否存在
        checkBaseInfo(bmClassGrade);

        int b1 = bmClassGradeMapper.updateById(bmClassGrade);

        if (b1 <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }
    }

    /**
     * 处理寒暑假特殊枚举值
     *
     * @param dto          入参
     * @param bmClassGrade 实体
     */
    private static void handlerSpecialIntention(BmClassGradeDTO dto, BmClassGrade bmClassGrade) {
        if (CollectionUtils.isNotEmpty(dto.getSpecialIntentionCurTime())) {
            bmClassGrade.setSpecialIntentionCurTime(JsonUtils.toJsonString(dto.getSpecialIntentionCurTime()));
        } else {
            bmClassGrade.setSpecialIntentionCurTime("");
        }
    }

    @Override
    public BmClassGradeDTO selectById(long id) {
        BmClassGrade bmClassGrade = CommonMybatisUtil.getById(id, bmClassGradeMapper);
        BmClassGradeDTO bmClassGradeDTO = BmClassGradeStructMapper.INSTANCE.entity2Dto(bmClassGrade);
        String specialIntentionCurTime = bmClassGrade.getSpecialIntentionCurTime();
        // 特殊处理
        if (StringUtils.isNotBlank(specialIntentionCurTime)) {
            List<String> intentionStrList = JsonUtils.parseObject(specialIntentionCurTime, List.class);
            List<IntentionCurTime> intentionList = new ArrayList<>();
            Objects.requireNonNull(intentionStrList).forEach(val -> intentionList.add(IntentionCurTime.get(val)));
            bmClassGradeDTO.setSpecialIntentionCurTime(intentionList);
        }
        return bmClassGradeDTO;
    }

    @Override
    public IPage<BmClassGradeDTO> page(BmClassGradeQuery query) {
        return bmClassGradeMapper.page(query, query.build());
    }

    @Override
    public List<BmClassGradeDTO> getNormalClassGradeList(List<IntentionCurTime> intentionCurTimeList) {
        LambdaQueryWrapper<BmClassGrade> wrapper = Wrappers.lambdaQuery(BmClassGrade.class);
        wrapper.in(BmClassGrade::getIntentionCurTime, intentionCurTimeList)
                .eq(BmClassGrade::getClassGradeStatus, ClassGradeStatus.NORMAL)
                .eq(BmClassGrade::getDelFlag, Delete.NO);
        return getBmClassGradeDTOS(wrapper);
    }

    /**
     * 获取班级信息列表
     *
     * @param bmClassGradeDTOList 待返回数据 List 特殊时间
     * @param bmClassGradeList    库内原数据 String 特殊时间
     * @return map
     */
    @NotNull
    private static Map<Long, BmClassGradeDTO> handlerSpecialIntention(List<BmClassGradeDTO> bmClassGradeDTOList, List<BmClassGrade> bmClassGradeList) {
        Map<Long, BmClassGradeDTO> cgDTOMap = bmClassGradeDTOList.stream().collect(Collectors.toMap(BmClassGradeDTO::getId, dto -> dto));
        for (BmClassGrade bmClassGrade : bmClassGradeList) {
            String specialIntentionCurTime = bmClassGrade.getSpecialIntentionCurTime();
            // 特殊处理
            if (StringUtils.isNotBlank(specialIntentionCurTime)) {
                BmClassGradeDTO bmClassGradeDTO = cgDTOMap.get(bmClassGrade.getId());
                if (Objects.nonNull(bmClassGradeDTO)) {
                    List<String> intentionStrList = JsonUtils.parseObject(specialIntentionCurTime, List.class);
                    List<IntentionCurTime> intentionList = new ArrayList<>();
                    Objects.requireNonNull(intentionStrList).forEach(val -> intentionList.add(IntentionCurTime.get(val)));
                    bmClassGradeDTO.setSpecialIntentionCurTime(intentionList);
                }
            }
        }
        return cgDTOMap;
    }

    @Override
    public Map<Long, List<Long>> selectByIdListForMap(List<Long> classGradeIdList) {

        LambdaQueryWrapper<BmStuClassGrade> wrapper = Wrappers.lambdaQuery(BmStuClassGrade.class);
        wrapper.in(BmStuClassGrade::getClassGradeId, classGradeIdList)
                .eq(BmStuClassGrade::getDelFlag, Delete.NO);
        List<BmStuClassGrade> bmStuClassGradeList = bmStuClassGradeMapper.selectList(wrapper);

        return bmStuClassGradeList.stream()
                .collect(Collectors.groupingBy(BmStuClassGrade::getClassGradeId,
                        Collectors.mapping(BmStuClassGrade::getStuId, Collectors.toList())));
    }

    @Override
    public List<BmClassGradeStuVo> selectDetailForStuById(Long id) {
        return bmClassGradeMapper.selectDetailForStuById(id);
    }

    @Override
    public Map<Long, BmClassGrade> selectInfoByIdListForMap(List<Long> idList) {
        if (CollectionUtils.isNotEmpty(idList)) {
            LambdaQueryWrapper<BmClassGrade> wrapper = Wrappers.lambdaQuery(BmClassGrade.class);
            wrapper.in(BmClassGrade::getId, idList)
                    .eq(BmClassGrade::getDelFlag, Delete.NO);
            List<BmClassGrade> bmClassGradeList = bmClassGradeMapper.selectList(wrapper);
            return bmClassGradeList.stream()
                    .collect(Collectors.toMap(BmClassGrade::getId, Function.identity()));
        }
        return Collections.emptyMap();
    }

    @Override
    public List<BmClassGradeDTO> selectAll() {
        LambdaQueryWrapper<BmClassGrade> wrapper = Wrappers.lambdaQuery(BmClassGrade.class);
        wrapper.eq(BmClassGrade::getDelFlag, Delete.NO)
                .eq(BmClassGrade::getClassGradeStatus, ClassGradeStatus.NORMAL);
        // 封装特殊意向时间
        return getBmClassGradeDTOS(wrapper);
    }

    @NotNull
    private List<BmClassGradeDTO> getBmClassGradeDTOS(LambdaQueryWrapper<BmClassGrade> wrapper) {
        List<BmClassGrade> bmClassGradeList = bmClassGradeMapper.selectList(wrapper);
        List<BmClassGradeDTO> bmClassGradeDTOList = BmClassGradeStructMapper.INSTANCE.entityList2DtoList(bmClassGradeList);
        Map<Long, BmClassGradeDTO> cgDTOMap = handlerSpecialIntention(bmClassGradeDTOList, bmClassGradeList);
        return new ArrayList<>(cgDTOMap.values());
    }

    /**
     * 校验名字是否重复，教室与教师是否存在
     */
    private void checkExistParams(BmClassGrade bmClassGrade) {
        // 查询名称是否重复
        LambdaQueryWrapper<BmClassGrade> wrapper = Wrappers.lambdaQuery(BmClassGrade.class);
        wrapper.eq(BmClassGrade::getClassGradeName, bmClassGrade.getClassGradeName())
                .eq(BmClassGrade::getDelFlag, Delete.NO)
                .last(LastSql.LIMIT_ONE);
        BmClassGrade grade = bmClassGradeMapper.selectOne(wrapper);

        if (Objects.nonNull(grade)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "班级名重复，请重新输入");
        }

        // 校验基础数据
        checkBaseInfo(bmClassGrade);
    }

    private void checkBaseInfo(BmClassGrade bmClassGrade) {
        // 查询教师是否存在
        if (Objects.nonNull(bmClassGrade.getTeaId())) {
            BmTeacher bmTeacher = CommonMybatisUtil.getById(bmClassGrade.getTeaId(), bmTeacherMapper);

            if (Objects.isNull(bmTeacher)) {
                throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前教师不存在");
            }
            bmClassGrade.setTeaName(bmTeacher.getTeaName());
        }

        // 教室是否存在
        if (Objects.nonNull(bmClassGrade.getClassroomId())) {
            BmClassroom bmClassroom = CommonMybatisUtil.getById(bmClassGrade.getClassroomId(), bmClassroomMapper);

            if (Objects.isNull(bmClassroom)) {
                throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前教室不存在");
            }
            bmClassGrade.setClassroomName(bmClassroom.getRoomName());
        }
    }
}
