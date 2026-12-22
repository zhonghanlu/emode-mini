package com.mini.biz.manager.course;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.ClassGradeStatus;
import com.mini.common.enums.str.CourseType;
import com.mini.common.enums.str.IntentionCurTime;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.service.*;
import com.mini.pojo.entity.course.BmClassGrade;
import com.mini.pojo.entity.course.BmStuClassGrade;
import com.mini.pojo.entity.org.BmClassroomIntention;
import com.mini.pojo.entity.org.BmTeacherIntention;
import com.mini.pojo.mapper.course.BmClassGradeStructMapper;
import com.mini.pojo.mapper.course.BmStuClassGradeStructMapper;
import com.mini.pojo.model.dto.course.BmClassGradeDTO;
import com.mini.pojo.model.dto.course.BmHandlerClassDTO;
import com.mini.pojo.model.dto.org.BmClassroomDTO;
import com.mini.pojo.model.dto.org.BmStudentDTO;
import com.mini.pojo.model.edit.course.BmClassGradeEdit;
import com.mini.pojo.model.query.course.BmClassGradeQuery;
import com.mini.pojo.model.request.course.BmClassGradeAddStuRequest;
import com.mini.pojo.model.request.course.BmClassGradeMoveOutRequest;
import com.mini.pojo.model.request.course.BmClassGradeMoveStuRequest;
import com.mini.pojo.model.request.course.BmClassGradeRequest;
import com.mini.pojo.model.vo.course.BmClassGradeStuVo;
import com.mini.pojo.model.vo.course.BmClassGradeVo;
import com.mini.pojo.model.vo.course.BmStuAlreadyVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2024/11/20 13:40
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmClassGradeBiz {

    private final BmClassGradeService bmClassGradeService;

    private final BmStudentService bmStudentService;

    private final BmStuClassGradeService bmStuClassGradeService;

    private final BmClassroomService bmClassroomService;

    private final BmHandlerClassService bmHandlerClassService;

    private final BmClassroomIntentionService bmClassroomIntentionService;

    private final BmTeacherIntentionService bmTeacherIntentionService;

    private final BmStuClassHourService bmStuClassHourService;

    private final BmCourseService bmCourseService;

    private final BmCourseScheduleItemService bmCourseScheduleItemService;

    /**
     * 分页
     */
    public IPage<BmClassGradeVo> page(BmClassGradeQuery query) {
        IPage<BmClassGradeDTO> page = bmClassGradeService.page(query);
        return page.convert(BmClassGradeStructMapper.INSTANCE::dto2Vo);
    }

    /**
     * 获取当条班级详情
     */
    public BmClassGradeVo getEntityById(Long id) {
        BmClassGradeDTO bmClassGradeDTO = bmClassGradeService.selectById(id);
        return BmClassGradeStructMapper.INSTANCE.dto2Vo(bmClassGradeDTO);
    }

    /**
     * 新增班级信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void insert(BmClassGradeRequest request) {
        // 获取待新增教师的意向时间是否有冲突
        checkTeacherLeisure(request.getTeaId(), request.getIntentionCurTime());

        // 查看待新增教室此时间段是否有空闲
        checkClassroomLeisure(request.getClassroomId(), request.getIntentionCurTime());

        // 新增基础信息
        BmClassGradeDTO classGradeDTO = bmClassGradeService.add(BmClassGradeStructMapper.INSTANCE.req2Dto(request));

        // 更新教师意向时间
        addTeacherIntention(request.getTeaId(), request.getIntentionCurTime(), classGradeDTO.getId(), request.getClassGradeName());

        // 新增新教室意向时间
        addClassroomIntentionTime(request.getClassroomId(), request.getIntentionCurTime(), classGradeDTO.getId(), request.getClassGradeName());
    }

    /**
     * 删除单条信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(long id) {
        BmClassGradeDTO bmClassGradeDTO = bmClassGradeService.selectById(id);

        // 删除数据
        bmClassGradeService.del(id);

        // 删除学生对应班级，班级对应教室与教师信息
        BmClassGradeEdit edit = BmClassGradeStructMapper.INSTANCE.dto2Edit(bmClassGradeDTO);
        handlerEnd(edit);

        // 删除班级对应的所有课表 课程数据
        bmCourseScheduleItemService.deleteByClassGradeId(id);
        bmCourseService.delByClassGradeId(id);
    }

    /**
     * 修改信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(BmClassGradeEdit edit) {
        BmClassGradeDTO bmClassGradeDTO = bmClassGradeService.selectById(edit.getId());
        if (Objects.isNull(bmClassGradeDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前待修改班级不存在");
        }

        if (ClassGradeStatus.END.equals(bmClassGradeDTO.getClassGradeStatus())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "班级状态为已结束不允许修改");
        }

        // 将班级结束 将所有学生移出班级
        if (ClassGradeStatus.END.equals(edit.getClassGradeStatus())) {
            handlerEnd(edit);
            bmClassGradeService.update(BmClassGradeStructMapper.INSTANCE.edit2Dto(edit));
            return;
        }

        // 修改意向时间
        if (Objects.nonNull(edit.getIntentionCurTime()) && !edit.getIntentionCurTime().equals(bmClassGradeDTO.getIntentionCurTime())) {
            // 将旧教师意向时间删除
            handlerTeacherIntentionTime(edit, bmClassGradeDTO);
            // 将旧教室意向时间删除
            handlerClassroomIntentionTime(edit, bmClassGradeDTO);
        }

        // 处理教师意向时间
        if (Objects.nonNull(edit.getTeaId()) && !edit.getTeaId().equals(bmClassGradeDTO.getTeaId())
                && edit.getIntentionCurTime().equals(bmClassGradeDTO.getIntentionCurTime())
        ) {
            handlerTeacherIntentionTime(edit, bmClassGradeDTO);
        }

        // 处理教室意向时间
        if (Objects.nonNull(edit.getClassroomId()) && !edit.getClassroomId().equals(bmClassGradeDTO.getClassroomId())
                && edit.getIntentionCurTime().equals(bmClassGradeDTO.getIntentionCurTime())
        ) {
            handlerClassroomIntentionTime(edit, bmClassGradeDTO);
        }

        // 更改班级基础信息
        bmClassGradeService.update(BmClassGradeStructMapper.INSTANCE.edit2Dto(edit));

        // 同步更改 教师与教室班级基础信息，以及学生关联班级的基础信息
        updateClassGradeInfo(edit.getId(), edit.getClassGradeName(), edit.getCurType());
    }

    /**
     * 修改班级信息 关联更新
     *
     * @param id             班级id
     * @param classGradeName 班级名称
     * @param curType        课程类型
     */
    public void updateClassGradeInfo(Long id, String classGradeName, CourseType curType) {
        // 教室 意向
        LambdaUpdateWrapper<BmClassroomIntention> updateWrapper1 = Wrappers.lambdaUpdate(BmClassroomIntention.class);
        updateWrapper1.eq(BmClassroomIntention::getClassGradeId, id)
                .set(BmClassroomIntention::getClassGradeName, classGradeName);
        boolean a = bmClassroomIntentionService.update(updateWrapper1);
        if (!a) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新教室意向时间失败");
        }
        // 教师 意向
        LambdaUpdateWrapper<BmTeacherIntention> updateWrapper2 = Wrappers.lambdaUpdate(BmTeacherIntention.class);
        updateWrapper2.eq(BmTeacherIntention::getClassGradeId, id)
                .set(BmTeacherIntention::getClassGradeName, classGradeName);
        boolean b = bmTeacherIntentionService.update(updateWrapper2);
        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新教师意向时间失败");
        }

        // 学生关联
        LambdaQueryWrapper<BmStuClassGrade> queryWrapper = Wrappers.lambdaQuery(BmStuClassGrade.class);
        queryWrapper.eq(BmStuClassGrade::getClassGradeId, id)
                .eq(BmStuClassGrade::getDelFlag, Delete.NO);
        List<BmStuClassGrade> bmStuClassGradeList = bmStuClassGradeService.list(queryWrapper);
        if (CollectionUtils.isEmpty(bmStuClassGradeList)) {
            return;
        }

        LambdaUpdateWrapper<BmStuClassGrade> updateWrapper3 = Wrappers.lambdaUpdate(BmStuClassGrade.class);
        updateWrapper3.eq(BmStuClassGrade::getClassGradeId, id)
                .set(BmStuClassGrade::getClassGradeName, classGradeName)
                .set(BmStuClassGrade::getCourseType, curType);
        boolean c = bmStuClassGradeService.update(updateWrapper3);
        if (!c) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新学生关联班级信息失败");
        }
    }

    /**
     * 班级结束
     */
    private void handlerEnd(BmClassGradeEdit edit) {
        Map<Long, List<BmStuClassGrade>> mappedForClassGradeIdList = bmStuClassGradeService.mapForClassGradeIdList(Collections.singletonList(edit.getId()));
        List<BmStuClassGrade> bmStuClassGradeList = mappedForClassGradeIdList.get(edit.getId());
        if (CollectionUtils.isNotEmpty(bmStuClassGradeList)) {
            List<Long> sutIdList = bmStuClassGradeList.stream().map(BmStuClassGrade::getStuId).collect(Collectors.toList());
            LambdaUpdateWrapper<BmStuClassGrade> wrapper = Wrappers.lambdaUpdate(BmStuClassGrade.class);
            wrapper.in(BmStuClassGrade::getStuId, sutIdList)
                    .eq(BmStuClassGrade::getDelFlag, Delete.NO)
                    .set(BmStuClassGrade::getClassGradeId, null)
                    .set(BmStuClassGrade::getClassGradeName, null)
                    .set(BmStuClassGrade::getCourseType, null);
            boolean b = bmStuClassGradeService.update(wrapper);
            if (!b) {
                throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "班级结束失败");
            }
        }
        // 清空教师与教室意向时间
        bmTeacherIntentionService.clearTeacherIntention(edit.getTeaId(), Collections.singletonList(edit.getIntentionCurTime()));
        bmClassroomIntentionService.clearClassroomIntention(edit.getClassroomId(), Collections.singletonList(edit.getIntentionCurTime()));
    }

    /**
     * 处理教室意向时间
     */
    private void handlerClassroomIntentionTime(BmClassGradeEdit edit, BmClassGradeDTO bmClassGradeDTO) {
        // 将旧教室意向时间删除
        bmClassroomIntentionService.clearClassroomIntention(bmClassGradeDTO.getClassroomId(), Collections.singletonList(bmClassGradeDTO.getIntentionCurTime()));
        // 校验当前教室的意向时间是否空闲
        checkClassroomLeisure(edit.getClassroomId(), edit.getIntentionCurTime());

        // 新增新教室意向时间
        addClassroomIntentionTime(edit.getClassroomId(), edit.getIntentionCurTime(), edit.getId(), edit.getClassGradeName());
    }

    /**
     * 新增当前教室的意向时间占用
     *
     * @param classroomId      教室
     * @param intentionCurTime 意向时间
     * @param classGradeId     班级id
     * @param classGradeName   班级名称
     */
    private void addClassroomIntentionTime(Long classroomId, IntentionCurTime intentionCurTime, Long classGradeId, String classGradeName) {
        BmClassroomIntention bmClassroomIntentionDb = new BmClassroomIntention();
        bmClassroomIntentionDb.setClassroomId(classroomId);
        bmClassroomIntentionDb.setIntentionCurTime(intentionCurTime);
        bmClassroomIntentionDb.setClassGradeId(classGradeId);
        bmClassroomIntentionDb.setClassGradeName(classGradeName);
        bmClassroomIntentionService.batchUpdateClassGrade(Collections.singletonList(bmClassroomIntentionDb));
    }


    /**
     * 校验当前教室是否有空闲意向时间
     */
    private void checkClassroomLeisure(Long classroomId, IntentionCurTime intentionCurTime) {
        // 查看待修改的教室此时间段是否有空闲
        BmClassroomIntention bmClassroomIntention = bmClassroomIntentionService
                .getClassroomIntentionByClassroomIdAndIntentionCurTime(classroomId, intentionCurTime);

        if (Objects.nonNull(bmClassroomIntention)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前教室意向时间有冲突");
        }
    }

    /**
     * 处理教师意向时间
     */
    private void handlerTeacherIntentionTime(BmClassGradeEdit edit, BmClassGradeDTO bmClassGradeDTO) {
        // 将旧教师意向时间删除
        bmTeacherIntentionService.clearTeacherIntention(bmClassGradeDTO.getTeaId(), Collections.singletonList(bmClassGradeDTO.getIntentionCurTime()));

        // 获取待更新教师的意向时间是否有冲突
        checkTeacherLeisure(edit.getTeaId(), edit.getIntentionCurTime());

        // 更新教师意向时间
        addTeacherIntention(edit.getTeaId(), edit.getIntentionCurTime(), edit.getId(), edit.getClassGradeName());
    }


    /**
     * 新增教师意向时间班级的占用
     *
     * @param teacherId        教师id
     * @param intentionCurTime 意向时间
     * @param classGradeId     班级id
     * @param classGradeName   班级名称
     */
    private void addTeacherIntention(Long teacherId, IntentionCurTime intentionCurTime, Long classGradeId, String classGradeName) {
        BmTeacherIntention bmTeacherIntention = new BmTeacherIntention();
        bmTeacherIntention.setTeacherId(teacherId);
        bmTeacherIntention.setClassGradeId(classGradeId);
        bmTeacherIntention.setClassGradeName(classGradeName);
        bmTeacherIntention.setIntentionCurTime(intentionCurTime);
        bmTeacherIntentionService.batchUpdateClassGrade(Collections.singletonList(bmTeacherIntention));
    }

    /**
     * 校验当前教师的意向时间是否空闲
     */
    private void checkTeacherLeisure(Long teaId, IntentionCurTime intentionCurTime) {
        BmTeacherIntention editTeacherIntention = bmTeacherIntentionService
                .getTeacherIntentionByTeacherIdAndIntentionCurTime(teaId, intentionCurTime);

        if (Objects.nonNull(editTeacherIntention)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前教师意向时间有冲突");
        }
    }

    /**
     * 根据班级信息查询班级对应的学生信息
     */
    public List<BmClassGradeStuVo> getDetailForStuById(Long id) {
        return bmClassGradeService.selectDetailForStuById(id);
    }

    /**
     * 已经分班学生移动学生至另一个班级
     */
    @Transactional(rollbackFor = Exception.class)
    public void moveStu(BmClassGradeMoveStuRequest request) {
        Long fromClassGradeId = request.getFromClassGradeId();
        Long toClassGradeId = request.getToClassGradeId();

        // 获取学生数据
        checkStuInfo(request.getStuId());

        // 获取两个班级数据
        Map<Long, BmClassGrade> bmClassGradeMap = bmClassGradeService.selectInfoByIdListForMap(Arrays.asList(fromClassGradeId, toClassGradeId));
        BmClassGrade fromClassGrade = bmClassGradeMap.get(fromClassGradeId);
        BmClassGrade toClassGrade = getBmClassGrade(bmClassGradeMap, toClassGradeId, fromClassGrade);

        // 校验两个班级数据是否为相同的课程类型
        if (!fromClassGrade.getCurType().equals(toClassGrade.getCurType())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前班级类型不一致，请重新选择");
        }

        // 校验现班级班级是否有空的位置
        checkRoomSize(toClassGradeId, toClassGrade);

        // 移动，修改学生班级
        BmStuClassGrade bmStuClassGrade = bmStuClassGradeService.selectByStuIdAndClassGradeId(request.getStuId(), fromClassGradeId);
        if (Objects.isNull(bmStuClassGrade)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "原班级学生数据不存在，请检查入参重新请求");
        }
        bmStuClassGrade.setClassGradeId(toClassGradeId);
        bmStuClassGrade.setClassGradeName(toClassGrade.getClassGradeName());
        // 数据库更新
        boolean b = bmStuClassGradeService.updateById(bmStuClassGrade);

        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "移动失败");
        }
    }

    @NotNull
    private static BmClassGrade getBmClassGrade(Map<Long, BmClassGrade> bmClassGradeMap, Long toClassGradeId, BmClassGrade fromClassGrade) {
        BmClassGrade toClassGrade = bmClassGradeMap.get(toClassGradeId);
        if (Objects.isNull(fromClassGrade) || Objects.isNull(toClassGrade)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "班级信息不存在");
        }
        return toClassGrade;
    }


    /**
     * 将学生移除此班级
     */
    @Transactional(rollbackFor = Exception.class)
    public void moveOut(BmClassGradeMoveOutRequest request) {
        Long stuId = request.getStuId();
        Long classGradeId = request.getClassGradeId();

        // 校验学生和班级数据
        checkStuAndClassGradeInfo(stuId, classGradeId);

        BmStuClassGrade bmStuClassGrade = bmStuClassGradeService.selectByStuIdAndClassGradeId(request.getStuId(), classGradeId);
        // 数据库更新
        UpdateWrapper<BmStuClassGrade> wrapper = new UpdateWrapper<>();
        wrapper.lambda().eq(BmStuClassGrade::getId, bmStuClassGrade.getId())
                .eq(BmStuClassGrade::getDelFlag, Delete.NO)
                .set(BmStuClassGrade::getCourseType, null)
                .set(BmStuClassGrade::getClassGradeId, null)
                .set(BmStuClassGrade::getClassGradeName, null);
        int i = bmStuClassGradeService.getBaseMapper().update(wrapper);

        if (i <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "移出失败");
        }
    }

    /**
     * 已经分班班级新增学生信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void classGradeAddStu(BmClassGradeAddStuRequest request) {
        Long stuId = request.getStuId();
        Long classGradeId = request.getClassGradeId();
        BmClassGradeAddStuRequest.StuType stuType = request.getStuType();

        // 获取学生数据
        BmStudentDTO bmStudentDTO = checkStuInfo(stuId);

        // 校验班级数据
        BmClassGradeDTO bmClassGradeDTO = bmClassGradeService.selectById(classGradeId);
        if (Objects.isNull(bmClassGradeDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前班级信息不存在");
        }

        if (bmClassGradeDTO.getClassGradeStatus().equals(ClassGradeStatus.END)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前班级已结束");
        }

        // 校验当前学生是否拥有此班级的课程类型
        Map<CourseType, Long> allTypeClassHour = bmStuClassHourService.getAllTypeClassHour(stuId);
        Long classHour = allTypeClassHour.get(bmClassGradeDTO.getCurType());
        if (Objects.isNull(classHour)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前学生未拥有当前班级课程类型");
        }

        switch (stuType) {
            case HANDLE_CLASS:
                handlerStuClass(bmClassGradeDTO, stuId, bmStudentDTO);
                break;
            case ALREADY_OUT:
                BmStuClassGrade bmStuClassGrade = bmStuClassGradeService.selectByStuIdOutOne(stuId);
                if (Objects.isNull(bmStuClassGrade)) {
                    throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前学生已分班级，请先移出班级");
                }

                bmStuClassGrade.setCourseType(bmClassGradeDTO.getCurType());
                bmStuClassGrade.setClassGradeId(classGradeId);
                bmStuClassGrade.setClassGradeName(bmClassGradeDTO.getClassGradeName());
                boolean b = bmStuClassGradeService.updateById(bmStuClassGrade);
                if (!b) {
                    throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "添加失败");
                }
                break;
            default:
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前学生类型错误");
        }

    }

    /**
     * 处理班级新增学生数据，类型为待分班类型
     */
    private void handlerStuClass(BmClassGradeDTO bmClassGradeDTO, Long stuId, BmStudentDTO bmStudentDTO) {
        // 校验班级教室是否有空位
        BmClassGrade bmClassGrade = BmClassGradeStructMapper.INSTANCE.dto2Entity(bmClassGradeDTO);
        checkRoomSize(bmClassGradeDTO.getId(), bmClassGrade);

        // 获取待分班数据
        BmHandlerClassDTO bmHandlerClassDTO = bmHandlerClassService.selectByStuIdAndCurTypeAndType(stuId, bmClassGrade.getCurType(), bmClassGrade.getClassGradeType());
        if (Objects.isNull(bmHandlerClassDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "待分班数据不一致，请重新确认入参");
        }

        // 新增学生与班级关系数据
        BmStuClassGrade bmStuClassGrade = new BmStuClassGrade();
        bmStuClassGrade.setId(IDGenerator.next());
        bmStuClassGrade.setStuId(stuId);
        bmStuClassGrade.setStuName(bmStudentDTO.getStuName());
        bmStuClassGrade.setCourseType(bmClassGrade.getCurType());
        bmStuClassGrade.setClassGradeId(bmClassGrade.getId());
        bmStuClassGrade.setClassGradeName(bmClassGrade.getClassGradeName());
        bmStuClassGrade.setDelFlag(Delete.NO);
        boolean b = bmStuClassGradeService.save(bmStuClassGrade);
        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "新增失败");
        }

        // 更新待分班数据
        bmHandlerClassService.confirmedHandlerClass(Collections.singletonList(bmHandlerClassDTO.getId()));
    }


    /**
     * 校验班级教室容量是否足够
     */
    private void checkRoomSize(Long toClassGradeId, BmClassGrade toClassGrade) {
        Map<Long, List<BmStuClassGrade>> classGradeMap = bmStuClassGradeService.mapForClassGradeIdList(Collections.singletonList(toClassGradeId));
        List<BmStuClassGrade> bmStuClassGradeList = classGradeMap.get(toClassGradeId);
        if (Objects.nonNull(bmStuClassGradeList)) {
            Long classroomId = toClassGrade.getClassroomId();
            BmClassroomDTO bmClassroomDTO = bmClassroomService.selectById(classroomId);
            if (Objects.isNull(bmClassroomDTO)) {
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前教室信息不存在");
            }
            if (bmStuClassGradeList.size() >= bmClassroomDTO.getRoomSize()) {
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前教室已满，请重新选择");
            }
        }
    }

    /**
     * 校验学生与班级数据
     */
    private void checkStuAndClassGradeInfo(Long stuId, Long classGradeId) {
        // 校验学生信息
        checkStuInfo(stuId);

        BmClassGradeDTO bmClassGradeDTO = bmClassGradeService.selectById(classGradeId);
        if (Objects.isNull(bmClassGradeDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前班级信息不存在");
        }

        BmStuClassGrade bmStuClassGrade = bmStuClassGradeService.selectByStuIdAndClassGradeId(stuId, classGradeId);
        if (Objects.isNull(bmStuClassGrade)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前学生暂未加入班级");
        }
    }

    /**
     * 校验学生信息
     */
    private BmStudentDTO checkStuInfo(Long stuId) {
        BmStudentDTO bmStudentDTO = bmStudentService.selectById(stuId);
        if (Objects.isNull(bmStudentDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前学生信息不存在");
        }
        return bmStudentDTO;
    }

    /**
     * 已分班 移除的学生信息
     */
    public List<BmStuAlreadyVo> alreadyOut() {
        List<BmStuClassGrade> bmStuClassGradeList = bmStuClassGradeService.selectAlreadyOutInfo();
        return BmStuClassGradeStructMapper.INSTANCE.entityList2VoList(bmStuClassGradeList);
    }
}
