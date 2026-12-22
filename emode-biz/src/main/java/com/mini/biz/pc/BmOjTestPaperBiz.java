package com.mini.biz.pc;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.oj.GoJudgeRun;
import com.mini.biz.oj.SimpleRun;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.RedisConstant;
import com.mini.common.enums.str.ProblemType;
import com.mini.common.enums.str.SubmitType;
import com.mini.common.enums.str.YesOrNo;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.model.LoginUser;
import com.mini.common.utils.LoginUtils;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.service.BmCourseService;
import com.mini.oj.judge.param.JudgeContext;
import com.mini.oj.judge.simple.BmSimpleInput;
import com.mini.oj.judge.simple.BmSimpleResult;
import com.mini.pc.service.*;
import com.mini.pojo.entity.pc.BmOjCategory;
import com.mini.pojo.entity.pc.BmOjTpItem;
import com.mini.pojo.entity.pc.BmOjTpLabel;
import com.mini.pojo.mapper.pc.BmOjStuPaperTempStructMapper;
import com.mini.pojo.mapper.pc.BmOjTestPaperStructMapper;
import com.mini.pojo.model.dto.pc.*;
import com.mini.pojo.model.edit.pc.BmOjStuPaperTempEdit;
import com.mini.pojo.model.edit.pc.BmOjTestPaperEdit;
import com.mini.pojo.model.edit.pc.BmOjTestPaperTempEdit;
import com.mini.pojo.model.query.pc.BmOjHandoutHomeworkQuery;
import com.mini.pojo.model.query.pc.BmOjHomeworkQuery;
import com.mini.pojo.model.query.pc.BmOjTestPaperQuery;
import com.mini.pojo.model.request.pc.*;
import com.mini.pojo.model.vo.pc.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.mini.biz.pc.BmOjProblemBiz.getBmOjSubmitDTO;

/**
 * @author zhl
 * @create 2025/4/23 13:54
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmOjTestPaperBiz {

    private final BmOjTestPaperService bmOjTestPaperService;

    private final BmOjTpItemService bmOjTpItemService;

    private final BmOjProblemService bmOjProblemService;

    private final BmOjStuPaperTempService bmOjStuPaperTempService;

    private final BmOjOptionSubmitService bmOjOptionSubmitService;

    private final BmOjCaseService bmOjCaseService;

    private final BmOjSubmitService bmOjSubmitService;

    private final BmOjTpLabelService bmOjTpLabelService;

    private final BmOjLabelService bmOjLabelService;

    private final BmOjCategoryService bmOjCategoryService;

    private final BmOjPOptionService bmOjPOptionService;

    private final BmOjCourseStuPaperService bmOjCourseStuPaperService;

    private final BmCourseService bmCourseService;

    private final SimpleRun simpleRun;

    private final GoJudgeRun goJudgeRun;

    /**
     * 分页查询
     */
    public IPage<BmOjTestPaperVo> page(BmOjTestPaperQuery query) {
        IPage<BmOjTestPaperDTO> bmOjTestPaperDTOIPage = bmOjTestPaperService.selectPage(query);
        IPage<BmOjTestPaperVo> paperVoIPage = bmOjTestPaperDTOIPage.convert(BmOjTestPaperStructMapper.INSTANCE::dto2vo);

        List<BmOjTestPaperVo> records = paperVoIPage.getRecords();
        List<Long> tpIdList = records.stream().map(BmOjTestPaperVo::getId).collect(Collectors.toList());

        Map<Long, List<BmOjTpLabel>> bmOjTpLabelMap = bmOjTpLabelService.selectByTpIdList(tpIdList);
        records.forEach(paper -> {
            Long labelId = paper.getId();
            List<BmOjTpLabel> bmOjTpLabelList = bmOjTpLabelMap.get(labelId);
            if (CollectionUtils.isNotEmpty(bmOjTpLabelList)) {
                paper.setTpLabelName(bmOjTpLabelList.stream().map(BmOjTpLabel::getLabelName).collect(Collectors.joining(",")));
            }
        });

        paperVoIPage.setRecords(records);
        return paperVoIPage;
    }

    /**
     * 新增
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(BmOjTestPaperRequest request) {
        BmOjTestPaperDTO bmOjTestPaperDTO = BmOjTestPaperStructMapper.INSTANCE.req2Dto(request);

        // 分类
        BmOjCategory bmOjCategory = bmOjCategoryService.selectById(request.getTpCategoryId());
        if (Objects.isNull(bmOjCategory)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前分类不存在");
        }
        bmOjTestPaperDTO.setTpCategoryName(bmOjCategory.getCategoryName());
        bmOjTestPaperDTO.setTpCategoryAncestors(bmOjCategory.getAncestors() + "," + bmOjCategory.getId());

        // 试卷id
        long paperId = IDGenerator.next();
        bmOjTestPaperDTO.setId(paperId);

        // 新增试卷主体
        List<Long> problemIdList = request.getProblemIdList();

        // 基础校验
        List<BmOjProblemDTO> bmOjProblemDTOList = bmOjProblemService.selectByIdList(problemIdList);
        if (CollectionUtils.isEmpty(bmOjProblemDTOList) || bmOjProblemDTOList.size() != problemIdList.size()) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前试卷问题有误");
        }

        // 封装数据入库
        List<BmOjTpItem> bmOjTpItemList = new ArrayList<>();
        for (Long problemId : problemIdList) {
            BmOjTpItem bmOjTpItem = new BmOjTpItem();
            bmOjTpItem.setId(IDGenerator.next());
            bmOjTpItem.setTpId(paperId);
            bmOjTpItem.setProblemId(problemId);
            bmOjTpItemList.add(bmOjTpItem);
        }

        // 根据标签id查询map
        Map<Long, BmOjLabelDTO> bmOjLabelDTOMap = bmOjLabelService.selectMapByIdList(request.getLabelIdList());

        List<BmOjTpLabel> bmOjTpLabelList = new ArrayList<>();
        request.getLabelIdList().forEach(labelId -> {
            BmOjTpLabel bmOjTpLabel = new BmOjTpLabel();
            bmOjTpLabel.setId(IDGenerator.next());
            bmOjTpLabel.setTpId(paperId);
            bmOjTpLabel.setLabelId(labelId);
            BmOjLabelDTO bmOjLabelDTO = bmOjLabelDTOMap.get(labelId);
            if (Objects.nonNull(bmOjLabelDTO)) {
                bmOjTpLabel.setLabelName(bmOjLabelDTO.getLabelName());
            }
            bmOjTpLabelList.add(bmOjTpLabel);
        });
        // 保存
        bmOjTpItemService.batchSave(bmOjTpItemList);
        bmOjTestPaperService.add(bmOjTestPaperDTO);
        bmOjTpLabelService.batchSave(bmOjTpLabelList);
    }

    /**
     * 删除
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(Long paperId) {
        // 主表删除
        bmOjTestPaperService.del(paperId);
        // 从表物理删除
        bmOjTpItemService.delByPaperId(paperId);
        // 删除标签
        bmOjTpLabelService.delByTpId(paperId);
    }

    /**
     * 修改
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(BmOjTestPaperEdit edit) {
        bmOjTestPaperService.update(edit);
    }

    /**
     * 详情
     */
    public BmOjTestPaperDetailVo detail(Long paperId) {
        BmOjTestPaperDetailVo bmOjTestPaperDetailVo;
        List<BmOjTpItemDetailVo> bmOjTpItemDetailVoList = new ArrayList<>();

        // 获取此试卷的所有问题基础数据
        BmOjTestPaperProblemDTO bmOjTestPaperProblemDTO = bmOjTestPaperService.selectPaperProblemDetail(paperId);
        bmOjTestPaperDetailVo = BmOjTestPaperStructMapper.INSTANCE.ppd2pdv(bmOjTestPaperProblemDTO);

        // 没有题目直接返回
        List<BmOjProblemPaperDTO> bmOjProblemPaperDTOList = bmOjTestPaperProblemDTO.getBmOjProblemPaperDTOList();
        if (CollectionUtils.isEmpty(bmOjProblemPaperDTOList)) {
            return bmOjTestPaperDetailVo;
        }

        // 处理所有问题详细数据,根据类型进行分组
        Map<ProblemType, List<BmOjProblemPaperDTO>> problemTypeListMap = bmOjProblemPaperDTOList.stream().collect(Collectors.groupingBy(BmOjProblemPaperDTO::getProblemType));

        // 是否有编程题
        List<BmOjProblemPaperDTO> operationProblemList = problemTypeListMap.getOrDefault(ProblemType.OPERATION, new ArrayList<>());
        if (CollectionUtils.isNotEmpty(operationProblemList)) {
            List<Long> problemIdList = operationProblemList.stream().map(BmOjProblemPaperDTO::getId).collect(Collectors.toList());
            BmOjTpItemDetailVo bmOjTpItemDetailVo = bmOjTestPaperService.selectPaperOperation(problemIdList);
            bmOjTpItemDetailVoList.add(bmOjTpItemDetailVo);
        }

        // 简单题目处理
        int sum = problemTypeListMap.values().stream().mapToInt(List::size).sum();
        int simpleNum = sum - operationProblemList.size();
        if (simpleNum > 0) {
            // 剔除 编程题
            problemTypeListMap.remove(ProblemType.OPERATION);
            // 汇总剩下的题目
            List<BmOjProblemPaperDTO> simpleProblemList = problemTypeListMap.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(simpleProblemList)) {
                List<Long> problemIdList = simpleProblemList.stream().map(BmOjProblemPaperDTO::getId).collect(Collectors.toList());
                List<BmOjTpItemDetailVo> bmOjTpItemDetailVoList1 = bmOjTestPaperService.selectPaperSimple(problemIdList);
                bmOjTpItemDetailVoList.addAll(bmOjTpItemDetailVoList1);
            }
        }

        // 塞入问题详细信息
        bmOjTestPaperDetailVo.setBmOjTpItemDetailVoList(bmOjTpItemDetailVoList);
        return bmOjTestPaperDetailVo;
    }

    /**
     * 学生作业
     */
    public IPage<BmOjTestPaperSelfVo> stuHomework(BmOjHomeworkQuery query) {
        LoginUser loginUser = LoginUtils.getLoginUser();
        Long studentId = loginUser.getStudentId();
        return bmOjTestPaperService.selectBySelf(studentId, query);
    }


    /**
     * 课堂讲义与作业
     */
    public IPage<BmOjHandoutHomeworkVo> handoutHomework(BmOjHandoutHomeworkQuery query) {
        query.setStuId(LoginUtils.getLoginUser().getStudentId());
        return bmCourseService.handoutHomework(query);
    }

    /**
     * 试卷提交
     */
    @Transactional(rollbackFor = Exception.class)
    public void submit(BmOjTestPaperSubmitRequest request) {
        Long onlyRelationId = request.getOnlyRelationId();

        // 当前试卷为普通试卷 非作业情况
        if (Objects.equals(1L, request.getOnlyRelationId())) {
            // 清空草稿
            LoginUser loginUser = LoginUtils.getLoginUser();
            Long studentId = loginUser.getStudentId();
            bmOjStuPaperTempService.delByOnlyRelationId(onlyRelationId, request.getPaperId(), studentId);

            // 新生成一个唯一id
            onlyRelationId = IDGenerator.next();
        } else {
            // 更新状态
            bmOjCourseStuPaperService.updateStatus(request.getOnlyRelationId(), YesOrNo.YES);
        }

        // 提交试卷数据
        submitPaper(request, onlyRelationId);
    }

    /**
     * 提交试卷数据
     */
    private void submitPaper(BmOjTestPaperSubmitRequest request, Long onlyRelationId) {
        Long paperId = request.getPaperId();
        LocalDateTime currentTime = LocalDateTime.now();
        // 选择题
        List<BmSimpleRequest> bmSimpleInputList = request.getBmSimpleInputList();
        if (CollectionUtils.isNotEmpty(bmSimpleInputList)) {
            bmSimpleInputList.forEach(item -> {
                Long problemId = item.getProblemId();
                List<Long> inputIdList = item.getInput();
                // 调用提交
                submitOption(onlyRelationId, problemId, inputIdList, paperId, currentTime);
            });
        }

        // 编程题
        List<BmOJSubmitOperateRequest> bmOJSubmitOperateRequestList = request.getBmOJSubmitOperateRequestList();
        if (CollectionUtils.isNotEmpty(bmOJSubmitOperateRequestList)) {
            bmOJSubmitOperateRequestList.forEach(item -> {
                // 调用提交
                submitOperate(onlyRelationId, item, paperId, currentTime);
            });
        }
    }

    /**
     * 提交操作题  需要封装TODO
     */
    private void submitOperate(Long onlyRelationId, BmOJSubmitOperateRequest request, Long paperId, LocalDateTime currentTime) {
        Long problemId = request.getProblemId();
        String codeInput = request.getCodeInput();
        // 校验题目
        BmOjProblemDTO bmOjProblemDTO = bmOjProblemService.selectById(problemId);
        if (!ProblemType.OPERATION.equals(bmOjProblemDTO.getProblemType())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "非操作题，提交方式有误");
        }

        // 校验测试用例是否充分
        List<BmOjCaseDTO> bmOjCaseDTOList = bmOjCaseService.selectByProblemIdForDto(problemId);
        if (CollectionUtils.isEmpty(bmOjCaseDTOList)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "操作题，测试用例不足");
        }

        // 新增题目提交
        BmOjSubmitDTO bmOjSubmitDTO = getBmOjSubmitDTO(request, problemId, codeInput);
        bmOjSubmitDTO.setSubmitType(SubmitType.PAPER);
        bmOjSubmitDTO.setOnlyRelationId(onlyRelationId);
        bmOjSubmitDTO.setPaperId(paperId);
        bmOjSubmitDTO.setCreateTime(currentTime); // 统一创建时间
        bmOjSubmitService.add(bmOjSubmitDTO);
        // 更新题目提交量
        bmOjProblemDTO.setProblemSubNum(bmOjProblemDTO.getProblemSubNum() + 1);
        bmOjProblemService.update(bmOjProblemDTO);

        // 运行代码
        JudgeContext judgeContext = JudgeContext.builder()
                .language(bmOjSubmitDTO.getLanguage())
                .code(codeInput)
                .problemId(problemId)
                .bmSubmitId(bmOjSubmitDTO.getId())
                .submitType(SubmitType.PAPER)
                .build();
        RedisUtils.publish(RedisConstant.OJ_JUDGE_THE_TOPIC, judgeContext);
    }

    /**
     * 单选提交 需要封装TODO
     */
    private void submitOption(Long onlyRelationId, Long problemId, List<Long> input, Long paperId, LocalDateTime currentTime) {
        BmOjProblemDTO bmOjProblemDTO = bmOjProblemService.selectById(problemId);
        if (ProblemType.OPERATION.equals(bmOjProblemDTO.getProblemType())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "操作题，提交方式有误");
        }

        // 保存选项提交
        String inputVal = bmOjPOptionService.selectByProblemIdAndOptionIdList(problemId, input);

        BmSimpleInput bmSimpleInput = new BmSimpleInput();
        bmSimpleInput.setProblemId(problemId);
        bmSimpleInput.setInput(input);
        // 提交计算
        BmSimpleResult bmSimpleResult = simpleRun.singleRun(bmSimpleInput);

        // 保存提交记录
        BmOjOptionSubmitDTO bmOjOptionSubmitDTO = new BmOjOptionSubmitDTO();
        bmOjOptionSubmitDTO.setId(IDGenerator.next());
        LoginUser loginUser = LoginUtils.getLoginUser();
        bmOjOptionSubmitDTO.setStuId(loginUser.getStudentId());
        bmOjOptionSubmitDTO.setProblemId(problemId);
        bmOjOptionSubmitDTO.setAnswerStatus(bmSimpleResult.isResult() ? YesOrNo.YES : YesOrNo.NO);
        bmOjOptionSubmitDTO.setOnlyRelationId(onlyRelationId);
        bmOjOptionSubmitDTO.setPaperId(paperId);
        bmOjOptionSubmitDTO.setSubmitType(SubmitType.PAPER);
        bmOjOptionSubmitDTO.setOptionInput(inputVal);
        bmOjOptionSubmitDTO.setOptionAnswer(String.join(",", bmSimpleResult.getAnswer()));
        bmOjOptionSubmitDTO.setScore(bmSimpleResult.isResult() ? bmOjProblemDTO.getProblemScore() : 0);
        bmOjOptionSubmitDTO.setCreateTime(currentTime); // 统一创建时间
        bmOjOptionSubmitService.add(bmOjOptionSubmitDTO);

        // 更新题目提交量
        bmOjProblemDTO.setProblemAcNum(bmOjProblemDTO.getProblemAcNum() + (bmOjOptionSubmitDTO.getAnswerStatus() == YesOrNo.YES ? 1 : 0));
        bmOjProblemDTO.setProblemSubNum(bmOjProblemDTO.getProblemSubNum() + 1);
        bmOjProblemService.update(bmOjProblemDTO);
    }


    /**
     * 试卷临时保存
     */
    @Transactional(rollbackFor = Exception.class)
    public void tempSave(BmOjTestPaperTempRequest request) {
        Long studentId = LoginUtils.getLoginUser().getStudentId();

        // 简单粗暴直接删除直接的删除
        bmOjStuPaperTempService.delByOnlyRelationId(request.getOnlyRelationId(), request.getPaperId(), studentId);

        List<BmOjStuPaperTempRequest> bmOjStuPaperTempRequestList = request.getBmOjStuPaperTempRequestList();
        List<BmOjStuPaperTempDTO> bmOjStuPaperTempDTOList = BmOjStuPaperTempStructMapper.INSTANCE.reqList2DtoList(bmOjStuPaperTempRequestList);
        bmOjStuPaperTempDTOList.forEach(item -> {
            item.setId(IDGenerator.next());
            item.setStuId(studentId);
            item.setOnlyRelationId(request.getOnlyRelationId());
            item.setPaperId(request.getPaperId());
        });
        bmOjStuPaperTempService.saveTemp(bmOjStuPaperTempDTOList);
    }

    /**
     * 草稿更新
     */
    @Transactional(rollbackFor = Exception.class)
    public void tempEdit(BmOjTestPaperTempEdit edit) {
        List<BmOjStuPaperTempEdit> bmOjStuPaperTempEditList = edit.getBmOjStuPaperTempEditList();
        List<BmOjStuPaperTempDTO> bmOjStuPaperTempDTOList = BmOjStuPaperTempStructMapper.INSTANCE.editList2DtoList(bmOjStuPaperTempEditList);
        // 数据结构没处理好
        bmOjStuPaperTempDTOList.forEach(item -> {
            item.setId(edit.getId());
            item.setOnlyRelationId(edit.getOnlyRelationId());
            item.setPaperId(edit.getPaperId());
        });
        bmOjStuPaperTempService.updateTemp(bmOjStuPaperTempDTOList);
    }

    /**
     * 试卷草稿获取
     */
    public List<BmOjStuPaperTempVo> tempGet(Long onlyRelationId, Long paperId) {
        LoginUser loginUser = LoginUtils.getLoginUser();
        Long studentId = loginUser.getStudentId();
        List<BmOjStuPaperTempDTO> bmOjStuPaperTempDTOList = bmOjStuPaperTempService.selectByPaperId(onlyRelationId, paperId, studentId);
        return BmOjStuPaperTempStructMapper.INSTANCE.dtoList2VoList(bmOjStuPaperTempDTOList);
    }
}
