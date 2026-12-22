package com.mini.biz.manager.course;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.mini.base.service.ISysConfigService;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.StuClassHourConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.CourseFileType;
import com.mini.common.enums.str.CourseStatus;
import com.mini.common.enums.str.SignStatus;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.thread.ThreadPoolUtils;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.service.*;
import com.mini.pc.service.BmOjCourseStuPaperService;
import com.mini.pc.service.BmOjTestPaperService;
import com.mini.pojo.entity.course.*;
import com.mini.pojo.entity.org.BmStudent;
import com.mini.pojo.entity.pc.BmOjCourseStuPaper;
import com.mini.pojo.mapper.course.BmCourseStructMapper;
import com.mini.pojo.model.dto.course.BmCourseDTO;
import com.mini.pojo.model.dto.org.BmPatStuRelationDTO;
import com.mini.pojo.model.dto.org.BmStuConsumeClassHourDTO;
import com.mini.pojo.model.dto.org.BmTeacherDTO;
import com.mini.pojo.model.dto.pc.BmOjTestPaperDTO;
import com.mini.pojo.model.edit.course.*;
import com.mini.pojo.model.query.course.BmCourseQuery;
import com.mini.pojo.model.request.course.BmCourseDistributeOjHomeworkRequest;
import com.mini.pojo.model.request.course.BmCourseRequest;
import com.mini.pojo.model.vo.course.BmCourseVo;
import com.mini.pojo.model.vo.course.BmStuCourseVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2024/11/20 13:41
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmCourseBiz {

    // 课程结束积分常量值
    private static final String COURSE_FINISH_SCORE = "course_finish_score";

    // 课程结束积分常量值
    private static final String COURSE_FINISH_REASON = "正课结束积分";

    private final BmCourseService bmCourseService;

    private final BmCourseStuSignService bmCourseStuSignService;

    private final BmCourseStuPicService bmCourseStuPicService;

    private final BmCourseNotesService bmCourseNotesService;

    private final BmStuClassGradeService bmStuClassGradeService;

    private final BmStudentService bmStudentService;

    private final BmLackCourseService bmLackCourseService;

    private final BmStuClassHourService bmStuClassHourService;

    private final BmPatStuRelationService bmPatStuRelationService;

    private final BmOjTestPaperService bmOjTestPaperService;

    private final BmOjCourseStuPaperService bmOjCourseStuPaperService;

    private final BmStuConsumeClassHourService bmStuConsumeClassHourService;

    private final BmTeacherService bmTeacherService;

    private final BmStuScoreService bmStuScoreService;

    private final BmStuScoreRecordService bmStuScoreRecordService;

    private final ISysConfigService sysConfigService;

    /**
     * 分页
     */
    public IPage<BmCourseVo> page(BmCourseQuery query) {
        // 获取当前登录老师信息
        BmTeacherDTO currentTeacher = bmTeacherService.getCurrentTeacherMaybeNull();
        query.setCurrentTeaId(1L);
        if (Objects.nonNull(currentTeacher)) {
            query.setCurrentTeaId(currentTeacher.getId());
        }

        // 默认查询待上课状态的课程
        if (Objects.isNull(query.getCourseStatus())) {
            // 查询当前教师是否有已上课列表数据
            query.setCourseStatus(CourseStatus.CLASS_HAS_STARTED);
            IPage<BmCourseDTO> classHasStartedPage = bmCourseService.page(query);
            if (CollectionUtils.isNotEmpty(classHasStartedPage.getRecords())) {
                return classHasStartedPage.convert(BmCourseStructMapper.INSTANCE::dto2Vo);
            } else {
                // 如果没有已上课数据，默认查询待上课列表
                query.setCourseStatus(CourseStatus.WAIT_FOR_CLASS);
            }
        }

        IPage<BmCourseDTO> page = bmCourseService.page(query);
        return page.convert(BmCourseStructMapper.INSTANCE::dto2Vo);
    }

    /**
     * 获取当条课程详情
     */
    public BmCourseVo getEntityById(Long id) {
        return bmCourseService.selectDetailById(id);
    }

    /**
     * 新增课程信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void insert(BmCourseRequest request) {
        bmCourseService.add(BmCourseStructMapper.INSTANCE.req2Dto(request));
    }

    /**
     * 删除单条信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(long id) {
        BmCourseDTO bmCourseDTO = bmCourseService.selectById(id);
        if (Objects.nonNull(bmCourseDTO) && !CourseStatus.WAIT_FOR_CLASS.equals(bmCourseDTO.getCourseStatus())) {
            throw new EModeServiceException("课程已开始，不可进行删除");
        }
        bmCourseService.del(id);
    }

    /**
     * 修改信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(BmCourseEdit edit) {
        BmCourseDTO bmCourseDTO = bmCourseService.selectById(edit.getId());
        if (Objects.nonNull(bmCourseDTO) && !CourseStatus.WAIT_FOR_CLASS.equals(bmCourseDTO.getCourseStatus())) {
            throw new EModeServiceException("课程已开始，不可进行修改");
        }
        bmCourseService.update(BmCourseStructMapper.INSTANCE.edit2Dto(edit));
    }

    /**
     * 学生上课签到
     */
    @Transactional(rollbackFor = Exception.class)
    public void stuSignIn(BmCourseStuSignEdit edit) {
        Long courseId = edit.getCourseId();
        // 校验课程是否存在
        BmCourseDTO bmCourseDTO = checkCourseExist(courseId);

        // 校验学生签到数据 仅可为已到 未到 不可为等待签到
        List<BmCourseStuSignEdit.StuSignStatusInfo> stuSignStatusInfoList = edit.getStuSignStatusInfoList();
        stuSignStatusInfoList.forEach(item -> {
            if (SignStatus.WAIT_ARRIVED.equals(item.getSignStatus())) {
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "签到信息不可为等待签到,可重复签到");
            }
        });

        if (CollectionUtils.isEmpty(stuSignStatusInfoList)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "签到信息不可为空");
        }

        // 根据班级判断当前是否为全部的学生签到信息
        LambdaQueryWrapper<BmStuClassGrade> wrapper = Wrappers.lambdaQuery(BmStuClassGrade.class);
        wrapper.eq(BmStuClassGrade::getClassGradeId, bmCourseDTO.getClassGradeId())
                .eq(BmStuClassGrade::getDelFlag, Delete.NO);
        long count = bmStuClassGradeService.count(wrapper);

        if (count != stuSignStatusInfoList.size()) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "签到信息不全,请重新键入全部学生签到信息");
        }

        // 根据课程id与学生id查询出所有信息，不存在的进行新增
        List<Long> stuIdList = stuSignStatusInfoList.stream()
                .map(BmCourseStuSignEdit.StuSignStatusInfo::getStuId).collect(Collectors.toList());
        List<BmCourseStuSign> bmCourseStuSignList = new ArrayList<>();
        Map<Long, BmCourseStuSign> bmCourseStuSignMap = bmCourseStuSignService.selectByIdListForMap(courseId, stuIdList);

        stuSignStatusInfoList.forEach(item -> {
            BmCourseStuSign bmCourseStuSign = new BmCourseStuSign();
            if (bmCourseStuSignMap.containsKey(item.getStuId())) {
                bmCourseStuSign = bmCourseStuSignMap.get(item.getStuId());
                bmCourseStuSign.setSignStatus(item.getSignStatus());
            } else {
                bmCourseStuSign.setId(IDGenerator.next());
                bmCourseStuSign.setCourseId(courseId);
                bmCourseStuSign.setStuId(item.getStuId());
                bmCourseStuSign.setSignStatus(item.getSignStatus());
                bmCourseStuSign.setDelFlag(Delete.NO);
            }
            bmCourseStuSignList.add(bmCourseStuSign);
        });

        boolean b = bmCourseStuSignService.saveOrUpdateBatch(bmCourseStuSignList);

        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "签到信息入库失败");
        }

        // 签到完成更新课程状态信息
        bmCourseDTO.setCourseStatus(CourseStatus.CLASS_HAS_STARTED);
        BmCourse bmCourse = BmCourseStructMapper.INSTANCE.dto2Entity(bmCourseDTO);
        boolean b1 = bmCourseService.updateById(bmCourse);
        if (!b1) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新课程状态信息失败");
        }
    }

    /**
     * 学生课中情况
     */
    @Transactional(rollbackFor = Exception.class)
    public void stuClassPic(BmCourseStuClassPicEdit edit) {
        Long courseId = edit.getCourseId();
        // 校验课程信息
        checkCourseExist(courseId);

        BmCourseStuPic bmCourseStuPic = new BmCourseStuPic();
        bmCourseStuPic.setId(IDGenerator.next());
        bmCourseStuPic.setCourseId(courseId);
        bmCourseStuPic.setStuId(edit.getStuId());
        bmCourseStuPic.setPicId(edit.getPicId());
        bmCourseStuPic.setDelFlag(Delete.NO);

        boolean b = bmCourseStuPicService.save(bmCourseStuPic);

        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "批量新增失败");
        }
    }

    /**
     * 删除学生课中情况
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteStuClassPic(BmCourseStuClassPicEdit edit) {
        bmCourseStuPicService.delByCourseIdAndStuIdAndFileId(edit.getCourseId(), edit.getStuId(), edit.getPicId());
    }

    /**
     * 课堂讲义与作业 TODO 逻辑过度冗余了，应优化出一个删除接口
     */
    @Transactional(rollbackFor = Exception.class)
    public void stuClassNotes(BmCourseStuClassNotesEdit edit) {
        Long courseId = edit.getCourseId();

        if (CollectionUtils.isEmpty(edit.getHandoutsIdList())) {
            bmCourseNotesService.deleteByCourseIdAndFileType(courseId, CourseFileType.HANDOUTS);
        }

        if (CollectionUtils.isEmpty(edit.getTaskIdList())) {
            bmCourseNotesService.deleteByCourseIdAndFileType(courseId, CourseFileType.TASK);
        }

        // 校验课程是否存在
        checkCourseExist(courseId);

        List<BmCourseNotes> bmCourseNotesList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(edit.getHandoutsIdList())) {
            // 全量删除之前的
            bmCourseNotesService.deleteByCourseIdAndFileType(courseId, CourseFileType.HANDOUTS);

            edit.getHandoutsIdList().forEach(item -> {
                BmCourseNotes bmCourseNotes = new BmCourseNotes();
                bmCourseNotes.setId(IDGenerator.next());
                bmCourseNotes.setCourseId(courseId);
                bmCourseNotes.setFileType(CourseFileType.HANDOUTS);
                bmCourseNotes.setFileId(item);
                bmCourseNotes.setDelFlag(Delete.NO);
                bmCourseNotesList.add(bmCourseNotes);
            });
        }

        if (CollectionUtils.isNotEmpty(edit.getTaskIdList())) {
            // 全量删除之前的
            bmCourseNotesService.deleteByCourseIdAndFileType(courseId, CourseFileType.TASK);

            edit.getTaskIdList().forEach(item -> {
                BmCourseNotes bmCourseNotes = new BmCourseNotes();
                bmCourseNotes.setId(IDGenerator.next());
                bmCourseNotes.setCourseId(courseId);
                bmCourseNotes.setFileType(CourseFileType.TASK);
                bmCourseNotes.setFileId(item);
                bmCourseNotes.setDelFlag(Delete.NO);
                bmCourseNotesList.add(bmCourseNotes);
            });
        }

        if (CollectionUtils.isNotEmpty(bmCourseNotesList)) {
            boolean b = bmCourseNotesService.saveBatch(bmCourseNotesList);
            if (!b) {
                throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "批量新增失败");
            }
        }
    }

    /**
     * 课程结束
     * 1.签到学生扣除课时
     * 2.未签到学生录入补课数据
     */
    @Transactional(rollbackFor = Exception.class)
    public void finish(BmCourseFinishEdit edit) {
        Long courseId = edit.getCourseId();
        // 校验课程信息是否存在
        BmCourseDTO bmCourseDTO = checkCourseExist(courseId);

        if (!CourseStatus.CLASS_HAS_STARTED.equals(bmCourseDTO.getCourseStatus())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "课程未开始");
        }

        // 根据课程 id 查询出根据签到信息分组的学生签到信息
        Map<SignStatus, List<BmCourseStuSign>> signStatusListMap = bmCourseStuSignService.selectByCourseIdForMap(courseId);

        // 获取全部学生数据信息
        List<Long> stuIdList = signStatusListMap.values()
                .stream()
                .flatMap(List::stream) // 将多个列表合并为一个流
                .map(BmCourseStuSign::getStuId) // 提取学生ID
                .collect(Collectors.toList()); // 收集到List<Long>中
        Map<Long, BmPatStuRelationDTO> bmPatriarchMap = bmPatStuRelationService.selectByStuIdListForMap(stuIdList);


        // 处理课时数据
        signStatusListMap.forEach((k, v) -> {
            long classHour = SignStatus.ARRIVED.equals(k) ? 20000L : 0L;
            // 扣减课时
            v.forEach(item -> {
                BmPatStuRelationDTO bmPatStuRelationDTO = bmPatriarchMap.get(item.getStuId());
                // 根据课程开始时间与结束时间计算课时
                bmStuClassHourService.handlerStuClassHour(item.getStuId(), bmCourseDTO.getCourseType(), StuClassHourConstant.SUBTRACT, classHour, bmPatStuRelationDTO.getPatPhone());
            });

            // 记录孩子消耗课时
            List<Long> currentStuIdList = v.stream()
                    .map(BmCourseStuSign::getStuId)
                    .collect(Collectors.toList());
            recordStuConsumeHour(currentStuIdList, bmCourseDTO, classHour);
        });

        // 未到进行缺课数据新增
        batchInsertLackCourse(signStatusListMap, bmCourseDTO);

        // 更新课程状态
        bmCourseDTO.setCourseStatus(CourseStatus.CLASS_HAS_END);
        bmCourseService.update(bmCourseDTO);

        // 学生积分更新
        ThreadPoolUtils.execute(() -> recordStuScore(signStatusListMap));
    }

    /**
     * 学生积分更新
     */
    private void recordStuScore(Map<SignStatus, List<BmCourseStuSign>> signStatusListMap) {
        long scoreLong = 0L;
        String score = sysConfigService.searchByKey(COURSE_FINISH_SCORE);
        if (StringUtils.isNoneEmpty(score)) {
            scoreLong = Long.parseLong(score);
        }
        List<BmCourseStuSign> bmCourseStuSignList = signStatusListMap.get(SignStatus.ARRIVED);
        List<Long> scoreStuIdList = bmCourseStuSignList.stream()
                .map(BmCourseStuSign::getStuId)
                .collect(Collectors.toList());
        bmStuScoreService.batchUpdateScore(scoreStuIdList, scoreLong);
        bmStuScoreRecordService.batchInsertScore(scoreStuIdList, COURSE_FINISH_REASON, scoreLong);
    }

    /**
     * 记录孩子消耗课时信息
     */
    private void recordStuConsumeHour(List<Long> stuIdList, BmCourseDTO bmCourseDTO, Long consumeClassHour) {
        Map<Long, BmStudent> bmStudentMap = bmStudentService.selectByIdListForMap(stuIdList);
        List<BmStuConsumeClassHourDTO> bmStuConsumeClassHourDTOList = new ArrayList<>();
        stuIdList.forEach(item -> {
            BmStudent bmStudent = bmStudentMap.get(item);
            if (Objects.nonNull(bmStudent)) {
                BmStuConsumeClassHourDTO bmStuConsumeClassHourDTO = new BmStuConsumeClassHourDTO();
                bmStuConsumeClassHourDTO.setId(IDGenerator.next());
                bmStuConsumeClassHourDTO.setStuId(item);
                bmStuConsumeClassHourDTO.setStuName(bmStudent.getStuName());
                bmStuConsumeClassHourDTO.setConsumeClassHour(consumeClassHour);
                bmStuConsumeClassHourDTO.setClassHourType(bmCourseDTO.getCourseType());
                bmStuConsumeClassHourDTO.setCurId(bmCourseDTO.getId());
                bmStuConsumeClassHourDTO.setCurName(bmCourseDTO.getCourseName());
                bmStuConsumeClassHourDTOList.add(bmStuConsumeClassHourDTO);
            }
        });
        bmStuConsumeClassHourService.batchSave(bmStuConsumeClassHourDTOList);
    }

    /**
     * 未到学生塞入缺课数据
     */
    private void batchInsertLackCourse(Map<SignStatus, List<BmCourseStuSign>> signStatusListMap, BmCourseDTO bmCourseDTO) {
        List<BmCourseStuSign> addLackCourseList = signStatusListMap.get(SignStatus.NON_ARRIVED);
        if (CollectionUtils.isNotEmpty(addLackCourseList)) {
            List<BmLackCourse> bmLackCourseList = new ArrayList<>();
            List<Long> stuIdList = signStatusListMap.values().stream()
                    .flatMap(List::stream) // 将多个列表合并为一个流
                    .map(BmCourseStuSign::getStuId) // 提取学生ID
                    .collect(Collectors.toList()); // 收集到List<Long>中

            Map<Long, BmStudent> bmStudentMap = bmStudentService.selectByIdListForMap(stuIdList);

            addLackCourseList.forEach(item -> {
                BmLackCourse bmLackCourse = new BmLackCourse();
                bmLackCourse.setId(IDGenerator.next());
                bmLackCourse.setClassGradeId(bmCourseDTO.getClassGradeId());
                bmLackCourse.setClassGradeName(bmCourseDTO.getClassGradeName());
                bmLackCourse.setCurType(bmCourseDTO.getCourseType());
                bmLackCourse.setCurName(bmCourseDTO.getCourseName());
                bmLackCourse.setCurId(bmCourseDTO.getId());
                bmLackCourse.setWeekOne(bmCourseDTO.getWeekOne());
                bmLackCourse.setLackStartTime(bmCourseDTO.getCourseStartTime());
                bmLackCourse.setLackEndTime(bmCourseDTO.getCourseEndTime());
                bmLackCourse.setStuId(item.getStuId());
                BmStudent bmStudent = bmStudentMap.get(item.getStuId());
                bmLackCourse.setStuName(Objects.nonNull(bmStudent) ? bmStudent.getStuName() : "学生不存在");
                bmLackCourse.setLackStatus(YesOrNo.NO);
                bmLackCourse.setDelFlag(Delete.NO);
                bmLackCourseList.add(bmLackCourse);
            });
            boolean b = bmLackCourseService.saveBatch(bmLackCourseList);
            if (!b) {
                throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "批量缺课新增失败");
            }
        }
    }

    /**
     * 校验课程是否存在
     */
    private BmCourseDTO checkCourseExist(Long courseId) {
        BmCourseDTO bmCourseDTO = bmCourseService.selectById(courseId);
        if (Objects.isNull(bmCourseDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "课程信息有误,请重新选择");
        }
        return bmCourseDTO;
    }

    /**
     * 课程id对应的学生信息
     */
    public List<BmStuCourseVo> courseStuInfo(Long courseId) {
        return bmCourseService.courseStuInfo(courseId);
    }

    /**
     * 课程分配OJ作业试卷 TODO: 表设计有误，建议增加分配主表，改动太大，暂不改动
     */
    @Transactional(rollbackFor = Exception.class)
    public void distributeOjHomework(BmCourseDistributeOjHomeworkRequest request) {
        Long courseId = request.getCourseId();
        BmCourseDTO bmCourseDTO = checkCourseExist(courseId);

        Long paperId = request.getPaperId();
        checkTestPaperExist(paperId);

        // 课程状态校验
        if (CourseStatus.WAIT_FOR_CLASS.equals(bmCourseDTO.getCourseStatus())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "课程暂未开始，不可分配作业");
        }

        // 简单当前课程是否已经分配作业
        List<BmOjCourseStuPaper> distributeList = bmOjCourseStuPaperService.selectByCourseId(courseId);
        if (CollectionUtils.isNotEmpty(distributeList)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前课程已经分配作业，调整修改作业，请勿重复分配");
        }

        // 获取此课程对应班级的所有学生
        List<Long> stuIdList = bmStuClassGradeService.selectStuIdListByClassGradeId(bmCourseDTO.getClassGradeId());
        if (CollectionUtils.isEmpty(stuIdList)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前班级学生数据不存在");
        }

        // 入库
        List<BmOjCourseStuPaper> bmOjCourseStuPaperList = new ArrayList<>();
        BmTeacherDTO bmTeacherDTO = bmTeacherService.getCurrentTeacher();
        Long teacherDTOId = bmTeacherDTO.getId();
        stuIdList.forEach(item -> {
            BmOjCourseStuPaper bmOjCourseStuPaper = new BmOjCourseStuPaper();
            bmOjCourseStuPaper.setId(IDGenerator.next());
            bmOjCourseStuPaper.setCourseId(courseId);
            bmOjCourseStuPaper.setStuId(item);
            bmOjCourseStuPaper.setPaperId(paperId);
            bmOjCourseStuPaper.setStatus(YesOrNo.NO);
            bmOjCourseStuPaper.setCreateBy(teacherDTOId); // 主动键入教师id
            bmOjCourseStuPaper.setDelFlag(Delete.NO);
            bmOjCourseStuPaperList.add(bmOjCourseStuPaper);
        });

        int b = bmOjCourseStuPaperService.batchSave(bmOjCourseStuPaperList);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "课程分配OJ作业试卷入库失败");
        }
    }

    /**
     * 检查试卷是否存在
     */
    private BmOjTestPaperDTO checkTestPaperExist(Long paperId) {
        BmOjTestPaperDTO bmOjTestPaperDTO = bmOjTestPaperService.selectById(paperId);
        if (Objects.isNull(bmOjTestPaperDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前试卷数据不存在");
        }
        return bmOjTestPaperDTO;
    }
}


