package com.mini.biz.manager.course;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.common.constant.CourseTime;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.RedisConstant;
import com.mini.common.enums.number.Delete;
import com.mini.common.enums.str.CourseStatus;
import com.mini.common.enums.str.CurScheduleType;
import com.mini.common.enums.str.IntentionCurTime;
import com.mini.common.enums.str.ProductType;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.date.DateUtil;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.service.*;
import com.mini.pojo.entity.course.BmCourseScheduleItem;
import com.mini.pojo.entity.course.BmStuClassGrade;
import com.mini.pojo.mapper.course.BmCourseScheduleStructMapper;
import com.mini.pojo.mapper.course.BmCourseStructMapper;
import com.mini.pojo.model.dto.course.*;
import com.mini.pojo.model.edit.course.BmCourseScheduleEdit;
import com.mini.pojo.model.query.course.BmCourseScheduleQuery;
import com.mini.pojo.model.request.course.BmCourseRequest;
import com.mini.pojo.model.request.course.BmCourseScheduleConfirmedRequest;
import com.mini.pojo.model.request.course.BmCourseScheduleRequest;
import com.mini.pojo.model.vo.course.BmCourseDetailVo;
import com.mini.pojo.model.vo.course.BmCourseScheduleDetailVo;
import com.mini.pojo.model.vo.course.BmCourseScheduleNewVo;
import com.mini.pojo.model.vo.course.BmCourseScheduleVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2024/11/20 13:42
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmCourseScheduleBiz {

    private final BmCourseScheduleService bmCourseScheduleService;

    private final BmClassGradeService bmClassGradeService;

    private final BmStuClassGradeService bmStuClassGradeService;

    private final BmCourseScheduleItemService bmCourseScheduleItemService;

    private final BmCourseService bmCourseService;

    /**
     * 分页
     */
    public IPage<BmCourseScheduleVo> page(BmCourseScheduleQuery query) {
        IPage<BmCourseScheduleDTO> page = bmCourseScheduleService.page(query);
        return page.convert(BmCourseScheduleStructMapper.INSTANCE::dto2Vo);
    }

    /**
     * 获取当条课表详情
     */
    public BmCourseScheduleDetailVo getEntityById(Long id) {
        BmCourseScheduleDetailDTO bmCourseScheduleDetailDTO = bmCourseScheduleService.selectById(id);
        BmCourseScheduleDetailVo bmCourseScheduleDetailVo = BmCourseScheduleStructMapper.INSTANCE.detailDto2DetailVo(bmCourseScheduleDetailDTO);
        List<BmCourseDetailDTO> curScheduleList = bmCourseScheduleDetailDTO.getCurScheduleList();
        Map<LocalDate, List<BmCourseDetailVo>> curScheduleMap = new HashMap<>();

        // 分组数据
        Map<LocalDate, List<BmCourseDetailDTO>> timeListMap = curScheduleList
                .stream()
                .peek(item -> item.setCourseStartTimeLocalDate(item.getCourseStartTime().toLocalDate()))
                .collect(Collectors.groupingBy(BmCourseDetailDTO::getCourseStartTimeLocalDate));
        // 获取区间
        List<LocalDate> datesBetween = DateUtil.getDatesBetween(bmCourseScheduleDetailDTO.getCurScheduleStarTime(), bmCourseScheduleDetailDTO.getCurScheduleEndTime());

        // 封装数据
        datesBetween.forEach(item -> {
            List<BmCourseDetailVo> bmCourseDetailVoList = new ArrayList<>();
            List<BmCourseDetailDTO> bmCourseDetailDTOList = timeListMap.get(item);
            if (CollectionUtils.isNotEmpty(bmCourseDetailDTOList)) {
                bmCourseDetailVoList = BmCourseStructMapper.INSTANCE.detailDTO2DetailVo(bmCourseDetailDTOList);
            }
            curScheduleMap.put(item, bmCourseDetailVoList);
        });
        bmCourseScheduleDetailVo.setCurScheduleMap(curScheduleMap);

        return bmCourseScheduleDetailVo;
    }

    /**
     * 新增课表信息
     */
    @Transactional(rollbackFor = Exception.class)
    public BmCourseScheduleNewVo previewCourseSchedule(BmCourseScheduleRequest request) {
        LocalDateTime curScheduleStarTime = request.getCurScheduleStarTime();
        LocalDateTime curScheduleEndTime = request.getCurScheduleEndTime();

        // 获取当前课表类型
        CurScheduleType curScheduleType = request.getCurScheduleType();
        curScheduleType = Objects.isNull(curScheduleType) ? CurScheduleType.DAILY : curScheduleType;

        // 1.校验入参时间是否小于当前时间
        checkCourseScheduleTime(curScheduleStarTime, curScheduleEndTime, 0);

        // 3.根据入参时间段 获取周次
        List<DayOfWeek> dayOfWeekList = DateUtil.getWeekdaysBetween(curScheduleStarTime, curScheduleEndTime);
        // 3.1.根据周次获取对应意向上课枚举值
        List<String> weekOneList = dayOfWeekList.stream()
                .map(item -> item.toString().toLowerCase())
                .collect(Collectors.toList());
        List<IntentionCurTime> intentionCurTimeList = IntentionCurTime.getListValByWeek(weekOneList);
        List<LocalDate> datesBetween = DateUtil.getDatesBetween(curScheduleStarTime, curScheduleEndTime);

        // 4.获取开启班级信息
        List<BmClassGradeDTO> bmClassGradeDTOList = bmClassGradeService.getNormalClassGradeList(intentionCurTimeList);

        if (CollectionUtils.isEmpty(bmClassGradeDTOList)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前时间段没有需要分班的数据");
        }

        // 根据意向时间进行分组
        Map<IntentionCurTime, List<BmClassGradeDTO>> intentionCurTimeMap = new HashMap<>();
        if (CurScheduleType.DAILY.equals(curScheduleType)) {
            intentionCurTimeMap = bmClassGradeDTOList.stream()
                    .collect(Collectors.groupingBy(BmClassGradeDTO::getIntentionCurTime));
        }
        if (CurScheduleType.HOLIDAY.equals(curScheduleType)) {
            completeIntentionCurTimeMap(intentionCurTimeMap, bmClassGradeDTOList);
        }


        // 5.根据班级创建课程信息
        List<Long> classGradeIdList = bmClassGradeDTOList.stream().map(BmClassGradeDTO::getId).collect(Collectors.toList());
        Map<Long, List<BmStuClassGrade>> bmStuClassGradeMap = bmStuClassGradeService.mapForClassGradeIdList(classGradeIdList);

        // 封装数据
        Map<LocalDate, List<BmCourseScheduleNewVo.BmCourseNewVo>> curScheduleMap =
                handlerCourseSchedule(datesBetween, intentionCurTimeMap, bmStuClassGradeMap);

        return BmCourseScheduleNewVo.builder()
                .curScheduleName("")
                .curScheduleStarTime(curScheduleStarTime)
                .curScheduleEndTime(curScheduleEndTime)
                .curScheduleMap(curScheduleMap)
                .build();
    }

    /**
     * 特殊意向时间对应的班级进行编排
     */
    private void completeIntentionCurTimeMap(Map<IntentionCurTime, List<BmClassGradeDTO>> intentionCurTimeMap, List<BmClassGradeDTO> bmClassGradeDTOList) {
        for (BmClassGradeDTO bmClassGradeDTO : bmClassGradeDTOList) {
            List<IntentionCurTime> specialIntentionCurTime = bmClassGradeDTO.getSpecialIntentionCurTime();
            if (CollectionUtils.isEmpty(specialIntentionCurTime)) {
                continue;
            }

            for (IntentionCurTime intentionCurTime : specialIntentionCurTime) {
                BmClassGradeDTO bmClassGradeDTO1 = cloneBmClassGradeDTO(bmClassGradeDTO);
                intentionCurTimeMap.computeIfAbsent(intentionCurTime, k -> new ArrayList<>()).add(bmClassGradeDTO1);
            }
        }
    }

    /**
     * 克隆出一个新对象，避免但对象重复引用
     *
     * @param bmClassGradeDTO 原对象
     * @return 新对象
     */
    private BmClassGradeDTO cloneBmClassGradeDTO(BmClassGradeDTO bmClassGradeDTO) {
        BmClassGradeDTO bmClassGradeDTO1 = new BmClassGradeDTO();
        bmClassGradeDTO1.setId(bmClassGradeDTO.getId());
        bmClassGradeDTO1.setClassGradeName(bmClassGradeDTO.getClassGradeName());
        bmClassGradeDTO1.setTeaId(bmClassGradeDTO.getTeaId());
        bmClassGradeDTO1.setTeaName(bmClassGradeDTO.getTeaName());
        bmClassGradeDTO1.setClassroomId(bmClassGradeDTO.getClassroomId());
        bmClassGradeDTO1.setClassroomName(bmClassGradeDTO.getClassroomName());
        bmClassGradeDTO1.setCurType(bmClassGradeDTO.getCurType());
        bmClassGradeDTO1.setClassGradeType(bmClassGradeDTO.getClassGradeType());
        bmClassGradeDTO1.setIntentionCurTime(bmClassGradeDTO.getIntentionCurTime());
        bmClassGradeDTO1.setSpecialIntentionCurTime(bmClassGradeDTO.getSpecialIntentionCurTime());
        bmClassGradeDTO1.setClassGradeStatus(bmClassGradeDTO.getClassGradeStatus());

        return bmClassGradeDTO1;
    }

    /**
     * 校验课表开始时间与结束时间
     *
     * @params queryOrAdd 0:查询 1:新增
     */
    private void checkCourseScheduleTime(LocalDateTime curScheduleStarTime, LocalDateTime curScheduleEndTime, int queryOrAdd) {
        if (LocalDateTime.now().isAfter(curScheduleStarTime)) {
            // 无法分配当天的课表
            LocalDate startDate = curScheduleStarTime.toLocalDate();
            if (LocalDate.now().equals(startDate)) {
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "无法分配当天课表");
            }
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "开始时间不能小于当前时间");
        }

        if (curScheduleStarTime.isAfter(curScheduleEndTime)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "开始时间不能大于结束时间");
        }

        // 2.校验入参时间是有有已分配课表
        if (1 == queryOrAdd) {
            boolean flag = bmCourseScheduleService.existsTime(curScheduleStarTime);
            if (flag) {
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "时间段已存在课表");
            }
        }
    }

    /**
     *
     */
    private Map<LocalDate, List<BmCourseScheduleNewVo.BmCourseNewVo>> handlerCourseSchedule(List<LocalDate> datesBetween, Map<IntentionCurTime, List<BmClassGradeDTO>> intentionCurTimeMap, Map<Long, List<BmStuClassGrade>> bmStuClassGradeMap) {
        Map<LocalDate, List<BmCourseScheduleNewVo.BmCourseNewVo>> curScheduleMap = new HashMap<>();
        datesBetween.forEach(date -> {
            List<BmCourseScheduleNewVo.BmCourseNewVo> bmCourseNewVoList = new ArrayList<>();
            List<BmClassGradeDTO> bmClassGradeDTOList1 = getFitBmClassGradeDTOList(intentionCurTimeMap, date);

            if (CollectionUtils.isNotEmpty(bmClassGradeDTOList1)) {
                // 封装数据
                bmClassGradeDTOList1.forEach(item -> {
                    BmCourseDTO bmCourseDTO = genderBmCourseDTO(bmStuClassGradeMap, date, item);
                    BmCourseScheduleNewVo.BmCourseNewVo bmCourseNewVo = BmCourseStructMapper.INSTANCE.dto2NewVo(bmCourseDTO);
                    bmCourseNewVoList.add(bmCourseNewVo);
                });
            }
            // 塞入汇总数据 根据课程开始时间进行排序
            bmCourseNewVoList.sort(Comparator.comparing(BmCourseScheduleNewVo.BmCourseNewVo::getCourseStartTime));
            curScheduleMap.put(date, bmCourseNewVoList);
        });
        return curScheduleMap;
    }

    /**
     * 获取符合当前时间段的班级信息
     *
     * @param intentionCurTimeMap 意向时间分组班级
     * @param date                当前时间
     * @decs 根据当前时间换算成意向时间进行匹配
     */
    @NotNull
    private static List<BmClassGradeDTO> getFitBmClassGradeDTOList(Map<IntentionCurTime, List<BmClassGradeDTO>> intentionCurTimeMap, LocalDate date) {
        List<IntentionCurTime> intentionCurTimeList = IntentionCurTime.getValByTime(date);
        // 根据时间 换周几，根据周几取对应的意向时间
        List<BmClassGradeDTO> bmClassGradeDTOList1 = new ArrayList<>();
        intentionCurTimeMap.forEach((key, val) -> {
            if (intentionCurTimeList.contains(key)) {
                // 无论假期还是正常课表，统一键入意向时间，如果是正常的课表此步骤多余，此步骤主用于假期课表
                val.forEach(item -> item.setIntentionCurTime(key));
                bmClassGradeDTOList1.addAll(val);
            }
        });
        return bmClassGradeDTOList1;
    }

    /**
     * 封装课程信息
     */
    private static BmCourseDTO genderBmCourseDTO(Map<Long, List<BmStuClassGrade>> bmStuClassGradeMap, LocalDate date, BmClassGradeDTO item) {
        BmCourseDTO bmCourseDTO = new BmCourseDTO();
        bmCourseDTO.setCourseType(item.getCurType());
        long no = RedisUtils.incrAtomicValue(RedisConstant.COURSE_NAME);
        String courseName = item.getCurType().getStringValue();
        if (item.getClassGradeType().equals(ProductType.LONG)) {
            courseName += "-长期" + no;
        }
        if (item.getClassGradeType().equals(ProductType.TRY)) {
            courseName += "-体验" + no;
        }
        bmCourseDTO.setCourseName(courseName);

        String upOrDown = IntentionCurTime.extractSubstringByDelimiter(item.getIntentionCurTime().getStringValue(), "_", 2);
        String oneOrTwo = IntentionCurTime.extractSubstringByDelimiter(item.getIntentionCurTime().getStringValue(), "_", 3);
        List<LocalTime> localTimeList = CourseTime.COURSE_TIME_MAP.get(upOrDown + "_" + oneOrTwo);
        if (CollectionUtils.isNotEmpty(localTimeList)) {
            bmCourseDTO.setCourseStartTime(LocalDateTime.of(date, localTimeList.get(0)));
            bmCourseDTO.setCourseEndTime(LocalDateTime.of(date, localTimeList.get(1)));
        }

        List<BmStuClassGrade> bmStuClassGradeList = bmStuClassGradeMap.get(item.getId());
        bmCourseDTO.setClassPersonSize(Objects.isNull(bmStuClassGradeList) ? 0 : bmStuClassGradeList.size());
        bmCourseDTO.setClassRoomId(item.getClassroomId());
        bmCourseDTO.setClassRoomName(item.getClassroomName());
        bmCourseDTO.setTeaId(item.getTeaId());
        bmCourseDTO.setTeaName(item.getTeaName());
        bmCourseDTO.setClassGradeId(item.getId());
        bmCourseDTO.setClassGradeName(item.getClassGradeName());
        return bmCourseDTO;
    }

    /**
     * 删除单条信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(long id) {
        // 查看此课表是否有未结束的课程
        int count = bmCourseScheduleItemService.existsCourseScheduleItem(id);
        if (count > 0) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "此课表有进行的课程，不允许删除");
        }
        // 删除数据
        bmCourseScheduleService.del(id);

        // 删除从表数据
        List<Long> courseIdList = bmCourseScheduleItemService.delByCourseScheduleId(id);

        // 删除课程数据
        bmCourseService.delBatch(courseIdList);

    }

    /**
     * 修改信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(BmCourseScheduleEdit edit) {
        // 基础课表信息
        bmCourseScheduleService.update(BmCourseScheduleStructMapper.INSTANCE.edit2Dto(edit));

        // 课程信息
        List<BmCourseRequest> editList = edit.getBmCourseRequestList();
        if (CollectionUtils.isEmpty(editList)) {
            return;
        }

        // 处理更新删除课程
        Map<Long, BmCourseRequest> courseRequestMap = editList.stream()
                .filter(br -> Objects.nonNull(br.getCourseId()))
                .collect(Collectors.toMap(BmCourseRequest::getCourseId, Function.identity()));

        // 当前课表对应的课程信息
        List<BmCourseScheduleItem> courseScheduleItemList = bmCourseScheduleItemService.selectByCourseScheduleId(edit.getId());
        List<Long> courseScheduleItemCourseIdList = courseScheduleItemList.stream()
                .map(BmCourseScheduleItem::getCurId)
                .collect(Collectors.toList());

        // 需修改的课程id
        List<Long> needUpdateIdList = new ArrayList<>(
                CollectionUtils.intersection(
                        courseRequestMap.keySet(),
                        courseScheduleItemCourseIdList
                )
        );

        // 需要删除的课程id
        List<Long> needDeleteIdList = new ArrayList<>(
                CollectionUtils.subtract(
                        courseScheduleItemCourseIdList,
                        courseRequestMap.keySet()
                )
        );

        // 需要新增的课程
        List<BmCourseRequest> toAddCourseList = editList.stream()
                .filter(br -> Objects.isNull(br.getCourseId()))
                .collect(Collectors.toList());

        // 所有课程信息
        List<BmCourseDTO> bmCourseDTOList = bmCourseService.selectByIdList(courseScheduleItemCourseIdList);
        Map<Long, BmCourseDTO> courseDTOMap = bmCourseDTOList.stream().collect(Collectors.toMap(BmCourseDTO::getId, Function.identity()));

        // 所有课表信息
        Map<Long, BmCourseScheduleItem> sItemMap = courseScheduleItemList.stream()
                .collect(Collectors.toMap(BmCourseScheduleItem::getCurId, Function.identity()));

        // 更新课程信息以及课表信息
        if (CollectionUtils.isNotEmpty(needUpdateIdList)) {
            handlerUpdate(needUpdateIdList, courseDTOMap, sItemMap, courseRequestMap);
        }
        // 删除课程信息以及课表信息
        if (CollectionUtils.isNotEmpty(needDeleteIdList)) {
            handlerDelete(needDeleteIdList, courseDTOMap, sItemMap);
        }
        // 新增课程信息
        if (CollectionUtils.isNotEmpty(toAddCourseList)) {
            handlerAdd(toAddCourseList, edit.getId());
        }
    }

    /**
     * 课表新增课程信息
     *
     * @param toAddCourseList    课表详细信息
     * @param bmCourseScheduleId 课表主键id
     */
    private void handlerAdd(List<BmCourseRequest> toAddCourseList, Long bmCourseScheduleId) {
        List<BmCourseDTO> bmCourseDTOList = BmCourseStructMapper.INSTANCE.reqList2DtoList(toAddCourseList);
        bmCourseDTOList.forEach(item -> {
            if (StringUtils.isBlank(item.getCourseName())) {
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "课程名称不能为空");
            }
            item.setCourseStatus(CourseStatus.WAIT_FOR_CLASS);
            item.setWeekOne(item.getCourseStartTime().getDayOfWeek().getValue());
            item.setId(IDGenerator.next());
        });
        bmCourseService.batchAdd(bmCourseDTOList);

        // 课表从表
        List<BmCourseScheduleItem> bmCourseScheduleItemList = new ArrayList<>();
        bmCourseDTOList.forEach(item -> {
            BmCourseScheduleItem bmCourseScheduleItem = new BmCourseScheduleItem();
            bmCourseScheduleItem.setId(IDGenerator.next());
            bmCourseScheduleItem.setRangeStartTime(item.getCourseStartTime());
            bmCourseScheduleItem.setRangeEndTime(item.getCourseEndTime());
            bmCourseScheduleItem.setCurId(item.getId());
            bmCourseScheduleItem.setCurName(item.getCourseName());
            bmCourseScheduleItem.setCurScheduleId(bmCourseScheduleId);
            bmCourseScheduleItem.setSort(0);
            bmCourseScheduleItem.setDelFlag(Delete.NO);
            bmCourseScheduleItemList.add(bmCourseScheduleItem);
        });
        // 事物失效问题  TODO
        boolean b = bmCourseScheduleItemService.saveBatch(bmCourseScheduleItemList);
        if (!b) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "批量新增失败");
        }
    }

    /**
     * 更新课程信息以及课表信息
     */
    private void handlerUpdate(List<Long> needUpdateIdList, Map<Long, BmCourseDTO> courseDTOMap,
                               Map<Long, BmCourseScheduleItem> sItemMap, Map<Long, BmCourseRequest> courseRequestMap) {
        List<BmCourseDTO> toUpdateList = new ArrayList<>();
        List<BmCourseScheduleItemDTO> toUpdateItemList = new ArrayList<>();

        needUpdateIdList.forEach(courseId -> {
            BmCourseDTO bmCourseDTO = courseDTOMap.get(courseId);
            BmCourseScheduleItem sItem = sItemMap.get(courseId);
            BmCourseRequest bmCourseRequest = courseRequestMap.get(courseId);
            if (Objects.nonNull(bmCourseDTO)
                    && Objects.nonNull(sItem)
                    && Objects.nonNull(bmCourseRequest)
                    && CourseStatus.WAIT_FOR_CLASS.equals(bmCourseDTO.getCourseStatus())) {
                // 封装数据
                BmCourseDTO toUpDTO = getBmCourseDTO(bmCourseRequest);
                toUpdateList.add(toUpDTO);
                BmCourseScheduleItemDTO scheduleItemDTO = getBmCourseScheduleItemDTO(sItem, bmCourseRequest);
                toUpdateItemList.add(scheduleItemDTO);
            }
        });
        bmCourseService.updateBatch(toUpdateList);
        bmCourseScheduleItemService.updateBatch(toUpdateItemList);
    }

    @NotNull
    private static BmCourseScheduleItemDTO getBmCourseScheduleItemDTO(BmCourseScheduleItem sItem, BmCourseRequest bmCourseRequest) {
        BmCourseScheduleItemDTO scheduleItemDTO = new BmCourseScheduleItemDTO();
        scheduleItemDTO.setId(sItem.getId());
        scheduleItemDTO.setRangeStartTime(bmCourseRequest.getCourseStartTime());
        scheduleItemDTO.setRangeEndTime(bmCourseRequest.getCourseEndTime());
        scheduleItemDTO.setCurId(bmCourseRequest.getCourseId());
        scheduleItemDTO.setCurName(bmCourseRequest.getCourseName());
        scheduleItemDTO.setCurScheduleId(sItem.getCurScheduleId());
        return scheduleItemDTO;
    }

    @NotNull
    private static BmCourseDTO getBmCourseDTO(BmCourseRequest bmCourseRequest) {
        BmCourseDTO toUpDTO = new BmCourseDTO();
        toUpDTO.setId(bmCourseRequest.getCourseId());
        toUpDTO.setCourseType(bmCourseRequest.getCourseType());
        toUpDTO.setCourseName(bmCourseRequest.getCourseName());
        toUpDTO.setWeekOne(bmCourseRequest.getCourseStartTime().getDayOfWeek().getValue());
        toUpDTO.setCourseStartTime(bmCourseRequest.getCourseStartTime());
        toUpDTO.setCourseEndTime(bmCourseRequest.getCourseEndTime());
        toUpDTO.setClassPersonSize(bmCourseRequest.getClassPersonSize());
        toUpDTO.setClassRoomId(bmCourseRequest.getClassRoomId());
        toUpDTO.setClassRoomName(bmCourseRequest.getClassRoomName());
        toUpDTO.setTeaId(bmCourseRequest.getTeaId());
        toUpDTO.setTeaName(bmCourseRequest.getTeaName());
        toUpDTO.setClassGradeId(bmCourseRequest.getClassGradeId());
        toUpDTO.setClassGradeName(bmCourseRequest.getClassGradeName());
        return toUpDTO;
    }

    /**
     * 删除课程信息以及课表信息
     */
    private void handlerDelete(List<Long> needDeleteIdList, Map<Long, BmCourseDTO> courseDTOMap, Map<Long, BmCourseScheduleItem> sItemMap) {
        List<Long> toDeleteList = new ArrayList<>();
        List<Long> toDeleteItemList = new ArrayList<>();

        needDeleteIdList.forEach(courseId -> {
            BmCourseDTO bmCourseDTO = courseDTOMap.get(courseId);
            BmCourseScheduleItem sItem = sItemMap.get(courseId);
            if (Objects.nonNull(bmCourseDTO)
                    && Objects.nonNull(sItem)
                    && CourseStatus.WAIT_FOR_CLASS.equals(bmCourseDTO.getCourseStatus())) {
                // 封装数据
                toDeleteList.add(courseId);
                toDeleteItemList.add(sItem.getId());
            }
        });
        bmCourseService.deleteBatch(toDeleteList);
        bmCourseScheduleItemService.deleteBatch(toDeleteItemList);
    }

    /**
     * 确认课表信息，入库
     */
    @Transactional(rollbackFor = Exception.class)
    public void confirmedCourseSchedule(BmCourseScheduleConfirmedRequest request) {
        LocalDateTime curScheduleStarTime = request.getCurScheduleStarTime();
        LocalDateTime curScheduleEndTime = request.getCurScheduleEndTime();
        // 1.根据入参数据进行基础校验参数
        checkCourseScheduleTime(curScheduleStarTime, curScheduleEndTime, 1);

        // 校验是否有空数据
        if (CollectionUtils.isEmpty(request.getBmCourseRequestList())) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前课程数据为空，无法保存课表");
        }

        // 2.封装课表的主表与从表信息
        BmCourseScheduleDTO bmCourseScheduleDTO = new BmCourseScheduleDTO();
        bmCourseScheduleDTO.setId(IDGenerator.next());
        bmCourseScheduleDTO.setCurScheduleName(request.getCurScheduleName());
        bmCourseScheduleDTO.setCurScheduleStarTime(curScheduleStarTime);
        bmCourseScheduleDTO.setCurScheduleEndTime(curScheduleEndTime);
        bmCourseScheduleDTO.setCurScheduleType(request.getCurScheduleType());
        bmCourseScheduleService.add(bmCourseScheduleDTO);

        // 3.封装课程信息
        List<BmCourseRequest> bmCourseRequestList = request.getBmCourseRequestList();
        // 批量新增
        handlerAdd(bmCourseRequestList, bmCourseScheduleDTO.getId());
    }

    /**
     * 刷新课表信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void refresh(Long courseScheduleId) {
        // 1.获取当前课表信息
        BmCourseScheduleDetailDTO bmCourseScheduleDetailDTO = bmCourseScheduleService.selectById(courseScheduleId);
        if (Objects.isNull(bmCourseScheduleDetailDTO) || CollectionUtils.isEmpty(bmCourseScheduleDetailDTO.getCurScheduleList())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前课表信息不存在");
        }

        // 2.获取当前课表已经分配课程的班级
        List<BmCourseDetailDTO> curScheduleList = bmCourseScheduleDetailDTO.getCurScheduleList();
        Set<Long> classGradeIdList = curScheduleList.stream()
                .map(BmCourseDetailDTO::getClassGradeId)
                .collect(Collectors.toSet());

        // 3.获取所有班级信息
        List<BmClassGradeDTO> bmClassGradeDTOList = bmClassGradeService.selectAll();

        // 4.取所有班级差集，不存在的班级进行添加
        List<BmClassGradeDTO> toAddClassGradeList = bmClassGradeDTOList.stream()
                .filter(item -> !classGradeIdList.contains(item.getId()))
                .collect(Collectors.toList());

        // 无后续新增情况，直接结束
        if (CollectionUtils.isEmpty(toAddClassGradeList)) {
            return;
        }

        // 5.根据课表时间进行判断当前班级是否需要分配课程
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime curScheduleEndTime = bmCourseScheduleDetailDTO.getCurScheduleEndTime();
        if (now.isAfter(curScheduleEndTime)) {
            return;
        }

        // 可新增课时时间段
        List<LocalDate> datesBetween = DateUtil.getDatesBetween(now, curScheduleEndTime);

        // 根据可新增课程时间段处理新增班级课程数据
        handlerCourse(courseScheduleId, bmCourseScheduleDetailDTO.getCurScheduleType(), toAddClassGradeList, datesBetween);
    }

    /**
     * 根据课表时间段处理新增班级课程数据
     */
    private void handlerCourse(Long courseScheduleId, CurScheduleType curScheduleType, List<BmClassGradeDTO> toAddClassGradeList, List<LocalDate> datesBetween) {
        // 5.1.根据班级意向时间封装结果入库数据
        Map<IntentionCurTime, List<BmClassGradeDTO>> curTimeListMap = new HashMap<>();
        if (CurScheduleType.DAILY.equals(curScheduleType)) {
            curTimeListMap = toAddClassGradeList.stream()
                    .collect(Collectors.groupingBy(BmClassGradeDTO::getIntentionCurTime));
        }
        if (CurScheduleType.HOLIDAY.equals(curScheduleType)) {
            completeIntentionCurTimeMap(curTimeListMap, toAddClassGradeList);
        }

        // 负责处理课程班级人数情况
        Map<Long, List<BmStuClassGrade>> bmStuClassGradeMap = bmStuClassGradeService.mapForClassGradeIdList(
                toAddClassGradeList.stream().map(BmClassGradeDTO::getId).collect(Collectors.toList())
        );

        // 5.2.待入库的课程数据
        List<BmCourseDTO> bmCourseDTOList = new ArrayList<>();
        // 5.3.待入库的课表从表数据
        List<BmCourseScheduleItem> bmCourseScheduleItemList = new ArrayList<>();

        // 5.4.封装数据
        Map<IntentionCurTime, List<BmClassGradeDTO>> finalCurTimeListMap = curTimeListMap;
        datesBetween.forEach(item -> {
            // 符合要求的班级，列表
            List<BmClassGradeDTO> fitBmClassGradeDTOList = getFitBmClassGradeDTOList(finalCurTimeListMap, item);

            if (CollectionUtils.isNotEmpty(fitBmClassGradeDTOList)) {
                // 封装课程信息
                fitBmClassGradeDTOList.forEach(classGradeDTO -> {
                    BmCourseDTO bmCourseDTO = genderBmCourseDTO(bmStuClassGradeMap, item, classGradeDTO);
                    bmCourseDTO.setCourseStatus(CourseStatus.WAIT_FOR_CLASS);
                    bmCourseDTO.setWeekOne(bmCourseDTO.getCourseStartTime().getDayOfWeek().getValue());
                    bmCourseDTO.setId(IDGenerator.next());
                    bmCourseDTOList.add(bmCourseDTO);

                    // 封装课表从表信息
                    BmCourseScheduleItem bmCourseScheduleItem = new BmCourseScheduleItem();
                    bmCourseScheduleItem.setId(IDGenerator.next());
                    bmCourseScheduleItem.setRangeStartTime(bmCourseDTO.getCourseStartTime());
                    bmCourseScheduleItem.setRangeEndTime(bmCourseDTO.getCourseEndTime());
                    bmCourseScheduleItem.setCurId(bmCourseDTO.getId());
                    bmCourseScheduleItem.setCurName(bmCourseDTO.getCourseName());
                    bmCourseScheduleItem.setCurScheduleId(courseScheduleId);
                    bmCourseScheduleItem.setSort(0);
                    bmCourseScheduleItem.setDelFlag(Delete.NO);
                    bmCourseScheduleItemList.add(bmCourseScheduleItem);
                });
            }
        });

        // 6.新增课程信息
        bmCourseService.batchAdd(bmCourseDTOList);
        bmCourseScheduleItemService.saveBatch(bmCourseScheduleItemList);
    }
}
