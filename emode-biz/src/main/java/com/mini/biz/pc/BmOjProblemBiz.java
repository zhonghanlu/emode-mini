package com.mini.biz.pc;

import cn.idev.excel.FastExcelFactory;
import cn.idev.excel.read.listener.PageReadListener;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mini.biz.oj.GoJudgeRun;
import com.mini.biz.oj.SimpleRun;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.RedisConstant;
import com.mini.common.enums.str.*;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.model.LoginUser;
import com.mini.common.utils.LoginUtils;
import com.mini.common.utils.redis.RedisUtils;
import com.mini.common.utils.str.StrUtil;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.manager.service.BmStuScoreService;
import com.mini.oj.judge.param.JudgeContext;
import com.mini.oj.judge.simple.BmSimpleInput;
import com.mini.oj.judge.simple.BmSimpleResult;
import com.mini.oj.service.BmOjLanguageService;
import com.mini.pc.service.*;
import com.mini.pojo.entity.pc.*;
import com.mini.pojo.mapper.pc.BmOjOperationStructMapper;
import com.mini.pojo.mapper.pc.BmOjProblemExplainStructMapper;
import com.mini.pojo.mapper.pc.BmOjProblemStructMapper;
import com.mini.pojo.model.dto.pc.*;
import com.mini.pojo.model.edit.pc.BmOjOperationDetailEdit;
import com.mini.pojo.model.edit.pc.BmOjProblemEdit;
import com.mini.pojo.model.query.pc.BmOjProblemQuery;
import com.mini.pojo.model.request.pc.*;
import com.mini.pojo.model.vo.pc.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zhl
 * @create 2025/4/18 11:12
 */
@Component
@RequiredArgsConstructor
public class BmOjProblemBiz {

    private final BmOjCategoryService bmOjCategoryService;

    private final BmOjLabelService bmOjLabelService;

    private final BmOjProblemService bmOjProblemService;

    private final BmOjCaseService bmOjCaseService;

    private final BmOjPOptionService bmOjPOptionService;

    private final BmOjAnswerService bmOjAnswerService;

    private final BmOjPLabelService bmOjPLabelService;

    private final BmOjOperationService bmOjOperationService;

    private final BmOjOptionSubmitService bmOjOptionSubmitService;

    private final BmOjSubmitService bmOjSubmitService;

    private final BmOjProblemExplainService bmOjProblemExplainService;

    private final BmOjLanguageService bmOjLanguageService;

    private final SimpleRun simpleRun;

    private final GoJudgeRun goJudgeRun;

    private final BmStuScoreService bmStuScoreService;

    // 提交唯一id前缀
    private static final String SUBMIT_UNIQUE_ID_PREFIX = "submit_unique_id:";

    // 提交测试唯一id前缀
    private static final String SUBMIT_TEST_UNIQUE_ID_PREFIX = "submit_test_unique_id:";

    /**
     * 问题分页查询
     */
    public IPage<BmOjProblemLabelVo> page(BmOjProblemQuery query) {
        IPage<BmOjProblemLabelVo> bmOjProblemLabelVoIPage = bmOjProblemService.selectPage(query);
        List<BmOjProblemLabelVo> records = bmOjProblemLabelVoIPage.getRecords();
        if (CollectionUtils.isNotEmpty(records)) {
            List<Long> problemIdList = records.stream().map(BmOjProblemLabelVo::getId).collect(Collectors.toList());
            List<BmOjProblemLabelVo> bmOjProblemLabelDTOList = bmOjProblemService.selectByProblemIdList(problemIdList);

            // 如果有编程题，将编程题的描述进行更换为标题
            List<Long> opertaionProblemIdList = bmOjProblemLabelDTOList.stream()
                    .filter(e -> ProblemType.OPERATION.equals(e.getProblemType()))
                    .map(BmOjProblemLabelVo::getId)
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(opertaionProblemIdList)) {
                Map<Long, BmOjOperation> bmOjOperationMap = bmOjOperationService.selectOperationByProblemIdList(opertaionProblemIdList);
                bmOjProblemLabelDTOList.stream()
                        .filter(e -> ProblemType.OPERATION.equals(e.getProblemType()))
                        .forEach(e -> {
                            BmOjOperation bmOjOperation = bmOjOperationMap.get(e.getId());
                            if (Objects.nonNull(bmOjOperation)) {
                                e.setProblemDescription(bmOjOperation.getTitle());
                            }
                        });
            }

            // 处理当前学生的提交记录
            LoginUser loginUser = LoginUtils.getLoginUser();
            Long studentId = loginUser.getStudentId();
            // 获取当前学生的提交记录
            Map<Long, Boolean> submitMap = bmOjSubmitService.selectSubmitIsAnswered(studentId, problemIdList);
            bmOjProblemLabelDTOList.forEach(e -> {
                if (submitMap.containsKey(e.getId())) {
                    e.setAnswered(submitMap.get(e.getId()));
                }
            });

            bmOjProblemLabelVoIPage.setRecords(bmOjProblemLabelDTOList);
        }
        return bmOjProblemLabelVoIPage;
    }

    /**
     * 新增问题
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(BmOjProblemRequest request) {
        ProblemType problemType = request.getProblemType();

        // 标签id
        List<Long> problemLabelIdList = request.getProblemLabelIdList();
        List<BmOjLabel> bmOjLabelList = bmOjLabelService.selectByIdList(problemLabelIdList);
        if (CollectionUtils.isEmpty(bmOjLabelList) || bmOjLabelList.size() != problemLabelIdList.size()) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前标签不存在");
        }

        // 分类id
        Long problemCategoryId = request.getProblemCategoryId();
        BmOjCategory bmOjCategory = bmOjCategoryService.selectById(problemCategoryId);
        if (Objects.isNull(bmOjCategory)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前分类不存在");
        }

        // 整理入库 问题主表数据新增
        long problemId = saveMasterProblem(request, bmOjCategory, problemLabelIdList);

        // 根据问题类型，新增对应问题选项与答案
        switch (problemType) {
            case S_CHOICE:
            case M_CHOICE:
            case ESTIMATE:
                List<BmOjOptionRequest> bmOjOptionRequestList = request.getBmOjOptionRequestList();
                // 基础校验
                if (CollectionUtils.isEmpty(bmOjOptionRequestList)) {
                    throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "非操作类题目，请键入选项内容与答案");
                }

                long count = bmOjOptionRequestList.stream().filter(BmOjOptionRequest::getIsAnswer).count();
                if (count <= 0) {
                    throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "非操作类题目，请键入选项答案，且只能有一个答案");
                }

                if (count > 1 && problemType != ProblemType.M_CHOICE) {
                    throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "非多选题，只能有一个答案");
                }

                // 问题选项与答案新增
                handlerSimpleProblem(bmOjOptionRequestList, problemId);
                break;
            case OPERATION:
                List<BmOjCaseRequest> bmOjCaseRequestList = request.getBmOjCaseRequestList();
                BmOjOperationRequest bmOjOperationRequest = request.getBmOjOperationRequest();
                // 基础校验
                if (Objects.isNull(bmOjOperationRequest)) {
                    throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "操作类题目，请键入题目详情");
                }

                if (CollectionUtils.isEmpty(bmOjCaseRequestList)) {
                    throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "操作类题目，请键入测试用例");
                }

                // 操作题处理入库
                handlerOperation(bmOjOperationRequest, problemId, bmOjCaseRequestList);
                break;
            default:
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前问题类型错误");
        }

    }

    /**
     * 导入问题  TODO：不支持大批量导入 等待成为新功能时再优化
     */
    @Transactional(rollbackFor = Exception.class)
    public void importProblem(MultipartFile file) {
        List<BmOjProblemDTO> bmOjProblemDTOList = new ArrayList<>();
        List<BmOjOperationDTO> bmOjOperationDTOList = new ArrayList<>();
        List<BmOjCase> bmOjCaseList = new ArrayList<>();

        try {
            FastExcelFactory.read(file.getInputStream(), BmOjProblemImportDTO.class, new PageReadListener<BmOjProblemImportDTO>(dataList -> {
                dataList.forEach(data -> {
                    long problemId = IDGenerator.next();
                    BmOjProblemDTO bmOjProblemDTO = new BmOjProblemDTO();
                    bmOjProblemDTO.setId(problemId);
                    bmOjProblemDTO.setProblemType(ProblemType.OPERATION);
                    bmOjProblemDTO.setProblemDescription(data.getProblemDescription());
                    bmOjProblemDTO.setProblemScore(data.getProblemScore());
                    bmOjProblemDTO.setProblemLevel(data.getProblemLevel());
                    bmOjProblemDTO.setProblemStatus(YesOrNo.NO);
                    bmOjProblemDTOList.add(bmOjProblemDTO);

                    BmOjOperationDTO bmOjOperationDTO = new BmOjOperationDTO();
                    bmOjOperationDTO.setId(IDGenerator.next());
                    bmOjOperationDTO.setProblemId(problemId);
                    bmOjOperationDTO.setMemoryLimit(data.getMemoryLimit());
                    bmOjOperationDTO.setTimeLimit(data.getTimeLimit());
                    bmOjOperationDTO.setTitle(data.getTitle());
                    bmOjOperationDTO.setInput(data.getInput());
                    bmOjOperationDTO.setOutput(data.getOutput());
                    bmOjOperationDTO.setExampleInput(data.getExampleInput());
                    bmOjOperationDTO.setExampleOutput(data.getExampleOutput());
                    bmOjOperationDTOList.add(bmOjOperationDTO);

                    BmOjCase bmOjCase1 = new BmOjCase();
                    bmOjCase1.setId(IDGenerator.next());
                    bmOjCase1.setProblemId(problemId);
                    bmOjCase1.setInputCase(data.getCaseInput1());
                    bmOjCase1.setOutputCase(data.getCaseOutput1());

                    BmOjCase bmOjCase2 = new BmOjCase();
                    bmOjCase2.setId(IDGenerator.next());
                    bmOjCase2.setProblemId(problemId);
                    bmOjCase2.setInputCase(data.getCaseInput2());
                    bmOjCase2.setOutputCase(data.getCaseOutput2());
                    bmOjCaseList.add(bmOjCase1);
                    bmOjCaseList.add(bmOjCase2);
                });
            })).sheet().doRead();
        } catch (IOException e) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "文件上传失败");
        }

        bmOjProblemService.batchSave(bmOjProblemDTOList);
        bmOjOperationService.batchSave(bmOjOperationDTOList);
        bmOjCaseService.batchSave(bmOjCaseList);
    }

    /**
     * 问题入库
     */
    private long saveMasterProblem(BmOjProblemRequest request, BmOjCategory bmOjCategory, List<Long> problemLabelIdList) {
        BmOjProblemDTO bmOjProblemDTO = new BmOjProblemDTO();
        long problemId = IDGenerator.next();
        bmOjProblemDTO.setId(problemId);
        bmOjProblemDTO.setProblemType(request.getProblemType());
        bmOjProblemDTO.setProblemDescription(request.getProblemDescription());
        bmOjProblemDTO.setProblemScore(request.getProblemScore());
        bmOjProblemDTO.setProblemLevel(request.getProblemLevel());
        bmOjProblemDTO.setProblemCategory(bmOjCategory.getCategoryName());
        bmOjProblemDTO.setProblemCategoryId(bmOjCategory.getId());
        bmOjProblemDTO.setProblemCategoryAncestors(bmOjCategory.getAncestors() + "," + bmOjCategory.getId());
        bmOjProblemDTO.setProblemStatus(YesOrNo.YES);
        bmOjProblemService.add(bmOjProblemDTO);

        // 新增标签
        batchSaveProblemLabel(problemLabelIdList, problemId);
        return problemId;
    }

    /**
     * 简单题目的入库 单选 多选 判断
     */
    private void handlerSimpleProblem(List<BmOjOptionRequest> bmOjOptionRequestList, long problemId) {
        List<BmOjPOption> bmOjPOptionList = new ArrayList<>();
        List<BmOjPOption> bmOjAnswerOptionList = new ArrayList<>();
        bmOjOptionRequestList.forEach(e -> {
            BmOjPOption bmOjPOption = new BmOjPOption();
            bmOjPOption.setId(IDGenerator.next());
            bmOjPOption.setProblemId(problemId);
            bmOjPOption.setProblemOption(e.getProblemOption());
            bmOjPOption.setProblemOContent(e.getProblemOContent());
            bmOjPOptionList.add(bmOjPOption);

            // 答案
            if (Boolean.TRUE.equals(e.getIsAnswer())) {
                bmOjAnswerOptionList.add(bmOjPOption);
            }
        });
        bmOjPOptionService.batchSave(bmOjPOptionList);


        // 答案入库
        List<BmOjAnswer> bmOjAnswerList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(bmOjAnswerOptionList)) {
            bmOjAnswerOptionList.forEach(optionReq -> {
                BmOjAnswer bmOjAnswer = new BmOjAnswer();
                bmOjAnswer.setId(IDGenerator.next());
                bmOjAnswer.setProblemId(problemId);
                bmOjAnswer.setAnswerVal(optionReq.getProblemOContent());
                bmOjAnswer.setAnswerOptionId(optionReq.getId());
                bmOjAnswerList.add(bmOjAnswer);
            });
        }
        bmOjAnswerService.batchSave(bmOjAnswerList);
    }

    /**
     * 操作题处理入库
     */
    private void handlerOperation(BmOjOperationRequest bmOjOperationRequest, long problemId, List<BmOjCaseRequest> bmOjCaseRequestList) {
        // 题目详情入库
        BmOjOperationDTO bmOjOperationDTO = BmOjOperationStructMapper.INSTANCE.req2dto(bmOjOperationRequest);
        bmOjOperationDTO.setId(IDGenerator.next());
        bmOjOperationDTO.setProblemId(problemId);
        bmOjOperationService.add(bmOjOperationDTO);

        // 用例添加
        List<BmOjCase> bmOjCaseList = new ArrayList<>();
        // 处理用例输出末尾空格
        bmOjCaseRequestList.forEach(e -> {
            BmOjCase bmOjCase = new BmOjCase();
            bmOjCase.setId(IDGenerator.next());
            bmOjCase.setProblemId(problemId);
            bmOjCase.setInputCase(e.getInputCase());
            String outputCase = e.getOutputCase();
            outputCase = StrUtil.removeLastSpace(outputCase);
            bmOjCase.setOutputCase(outputCase);
            bmOjCaseList.add(bmOjCase);
        });
        bmOjCaseService.batchSave(bmOjCaseList);
    }

    /**
     * 问题详情
     */
    public BmOjProblemVo detail(Long problemId) {
        // 初始化返回对象
        BmOjProblemVo bmOjProblemVo = new BmOjProblemVo();
        BmOjProblemDTO bmOjProblemDTO = bmOjProblemService.selectById(problemId);

        // 为空直接返回
        if (Objects.isNull(bmOjProblemDTO)) {
            return bmOjProblemVo;
        }

        // 基础信息转换
        bmOjProblemVo = BmOjProblemStructMapper.INSTANCE.dto2vo(bmOjProblemDTO);

        // 获取标签数据
        List<BmOjLabelSimpleVo> bmOjLabelSimpleVoList = bmOjPLabelService.selectByProblemId(problemId);
        bmOjProblemVo.setBmOjLabelSimpleVoList(bmOjLabelSimpleVoList);

        switch (bmOjProblemDTO.getProblemType()) {
            case S_CHOICE:
            case M_CHOICE:
            case ESTIMATE:
                // 简单题目 根据问题编号查询选项与答案
                List<BmOjOptionDetailVo> bmOjOptionDetailVoList = bmOjPOptionService.selectByProblemId(problemId);
                List<BmOjAnswerDetailVo> bmOjAnswerDetailVoList = bmOjAnswerService.selectByProblemId(problemId);
                bmOjProblemVo.setSimpleProblemVo(BmOjProblemVo.SimpleProblemVo.builder().bmOjOptionDetailVoList(bmOjOptionDetailVoList).bmOjAnswerDetailVoList(bmOjAnswerDetailVoList).build());
                break;
            case OPERATION:
                // 操作题
                BmOjOperationVo bmOjOperationVo = bmOjOperationService.selectByProblemId(problemId);
                List<BmOjCaseDetailVo> bmOjCaseDetailVoList = bmOjCaseService.selectByProblemId(problemId);
                bmOjProblemVo.setOperationProblemVo(BmOjProblemVo.OperationProblemVo.builder()
                        .bmOjOperationVo(bmOjOperationVo)
                        .bmOjCaseDetailVoList(bmOjCaseDetailVoList).build());
                break;
        }
        return bmOjProblemVo;
    }

    /**
     * 修改问题基本信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(BmOjProblemEdit edit) {
        Long problemId = edit.getId();

        // 基础数据校验
        BmOjProblemDTO bmOjProblemDTO = checkProblemExist(problemId);
        ProblemType problemType = bmOjProblemDTO.getProblemType();

        // 分类数据校验
        Long problemCategoryId = edit.getProblemCategoryId();
        BmOjCategory bmOjCategory = bmOjCategoryService.selectById(problemCategoryId);
        if (Objects.nonNull(problemCategoryId) && Objects.isNull(bmOjCategory)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "分类不存在");
        }
        // 标签数据校验
        List<Long> labelIdList = edit.getProblemLabelIdList();
        List<BmOjLabel> bmOjLabelList = bmOjLabelService.selectByIdList(labelIdList);
        if (CollectionUtils.isNotEmpty(labelIdList) && bmOjLabelList.size() != labelIdList.size()) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "部分标签不存在");
        }

        // 基础数据转换
        bmOjProblemDTO = BmOjProblemStructMapper.INSTANCE.edit2Dto(edit);

        // 分类数据赋值
        bmOjProblemDTO.setProblemType(problemType);
        bmOjProblemDTO.setProblemCategoryId(problemCategoryId);
        bmOjProblemDTO.setProblemCategory(bmOjCategory.getCategoryName());
        bmOjProblemDTO.setProblemCategoryAncestors(bmOjCategory.getAncestors() + "," + bmOjCategory.getId());
        // 标签数据赋值，删除之前的 ，全量修改
        if (CollectionUtils.isNotEmpty(labelIdList)) {
            bmOjPLabelService.removeAllByProblemId(problemId);
            // 批量新增
            batchSaveProblemLabel(labelIdList, problemId);
        }
        // 更新主表信息
        bmOjProblemService.update(bmOjProblemDTO);

        // 如果此题为操作题则更新操作主表信息
        BmOjOperationDetailEdit bmOjOperationDetailEdit = edit.getBmOjOperationRequest();
        if (Objects.equals(bmOjProblemDTO.getProblemType(), ProblemType.OPERATION) && Objects.nonNull(bmOjOperationDetailEdit)) {
            BmOjOperationDTO bmOjOperationDTO = BmOjOperationStructMapper.INSTANCE.edit2Dto(bmOjOperationDetailEdit);
            bmOjOperationService.update(bmOjOperationDTO);
        }

        // 更新答案选项
        List<BmOjOptionAnswerEdit> bmOjOptionRequestList = edit.getBmOjOptionRequestList();
        if (CollectionUtils.isNotEmpty(bmOjOptionRequestList)) {
            // 删除当前题目之前的答案选项
            bmOjAnswerService.removeAllByProblemId(problemId);
            // 新增当前题目答案
            List<BmOjOptionAnswerEdit> answerList = bmOjOptionRequestList.stream().filter(BmOjOptionAnswerEdit::getIsAnswer).collect(Collectors.toList());

            List<BmOjAnswer> bmOjAnswerList = new ArrayList<>();
            answerList.forEach(e -> {
                BmOjAnswer bmOjAnswer = new BmOjAnswer();
                bmOjAnswer.setId(IDGenerator.next());
                bmOjAnswer.setProblemId(problemId);
                bmOjAnswer.setAnswerVal(e.getProblemOContent());
                bmOjAnswer.setAnswerOptionId(e.getOptionId());
                bmOjAnswerList.add(bmOjAnswer);
            });
            bmOjAnswerService.batchSave(bmOjAnswerList);
        }
    }

    /**
     * 删除问题
     */
    @Transactional(rollbackFor = Exception.class)
    public void del(Long problemId) {
        // 判断当前问题类型
        BmOjProblemDTO bmOjProblemDTO = checkProblemExist(problemId);

        switch (bmOjProblemDTO.getProblemType()) {
            case S_CHOICE:
            case M_CHOICE:
            case ESTIMATE:
                // 简单题目
                bmOjPOptionService.removeAllByProblemId(problemId);
                bmOjAnswerService.removeAllByProblemId(problemId);
                break;
            case OPERATION:
                // 操作题
                bmOjOperationService.removeAllByProblemId(problemId);
                bmOjCaseService.removeAllByProblemId(problemId);
                break;
            default:
                throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "问题类型错误");
        }
        bmOjProblemService.del(problemId);
    }

    /**
     * 批量新增问题标签关联
     */
    private void batchSaveProblemLabel(List<Long> labelIdList, long problemId) {
        List<BmOjPLabel> bmOjPLabelList = new ArrayList<>();
        labelIdList.forEach(e -> {
            BmOjPLabel bmOjPLabel = new BmOjPLabel();
            bmOjPLabel.setId(IDGenerator.next());
            bmOjPLabel.setProblemId(problemId);
            bmOjPLabel.setLabelId(e);
            bmOjPLabelList.add(bmOjPLabel);
        });
        bmOjPLabelService.batchSave(bmOjPLabelList);
    }

    /**
     * 选择提交
     */
    @Transactional(rollbackFor = Exception.class)
    public BmOJSubmitOptionVo submitOption(BmOJSubmitOptionRequest request) {
        Long problemId = request.getProblemId();
        List<Long> inputList = request.getInput();
        String inputVal = bmOjPOptionService.selectByProblemIdAndOptionIdList(problemId, inputList);

        BmOjProblemDTO bmOjProblemDTO = checkProblemExist(problemId);
        if (ProblemType.OPERATION.equals(bmOjProblemDTO.getProblemType())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "操作题，提交方式有误");
        }

        BmSimpleInput bmSimpleInput = new BmSimpleInput();
        bmSimpleInput.setProblemId(problemId);
        bmSimpleInput.setInput(inputList);
        // 提交计算
        BmSimpleResult bmSimpleResult = simpleRun.singleRun(bmSimpleInput);

        // 保存提交记录
        BmOjOptionSubmitDTO bmOjOptionSubmitDTO = new BmOjOptionSubmitDTO();
        bmOjOptionSubmitDTO.setId(IDGenerator.next());
        LoginUser loginUser = LoginUtils.getLoginUser();
        bmOjOptionSubmitDTO.setStuId(loginUser.getStudentId());
        bmOjOptionSubmitDTO.setProblemId(problemId);
        bmOjOptionSubmitDTO.setAnswerStatus(bmSimpleResult.isResult() ? YesOrNo.YES : YesOrNo.NO);
        bmOjOptionSubmitDTO.setOnlyRelationId(0L);
        bmOjOptionSubmitDTO.setSubmitType(SubmitType.SIMPLE);
        bmOjOptionSubmitDTO.setOptionInput(inputVal);
        bmOjOptionSubmitDTO.setOptionAnswer(String.join(",", bmSimpleResult.getAnswer()));
        bmOjOptionSubmitDTO.setScore(bmSimpleResult.isResult() ? bmOjProblemDTO.getProblemScore() : 0);
        bmOjOptionSubmitService.add(bmOjOptionSubmitDTO);

        // 更新题目提交量
        bmOjProblemDTO.setProblemAcNum(bmOjProblemDTO.getProblemAcNum() + (bmOjOptionSubmitDTO.getAnswerStatus() == YesOrNo.YES ? 1 : 0));
        bmOjProblemDTO.setProblemSubNum(bmOjProblemDTO.getProblemSubNum() + 1);
        bmOjProblemService.update(bmOjProblemDTO);

        // 封装结果返回
        BmOJSubmitOptionVo bmOJSubmitOptionVo = new BmOJSubmitOptionVo();
        bmOJSubmitOptionVo.setProblemId(problemId);
        bmOJSubmitOptionVo.setInput(bmSimpleResult.getInput());
        bmOJSubmitOptionVo.setAnswer(bmSimpleResult.getAnswerIdList());
        bmOJSubmitOptionVo.setResult(bmSimpleResult.isResult());
        return bmOJSubmitOptionVo;
    }

    /**
     * 操作提交
     */
    @Transactional(rollbackFor = Exception.class)
    public BmOJSubmitOperateVo submitOperate(BmOJSubmitOperateRequest request) {
        Long problemId = request.getProblemId();
        String codeInput = request.getCodeInput();

        // 校验题目
        BmOjProblemDTO bmOjProblemDTO = checkProblemExist(problemId);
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
        bmOjSubmitService.add(bmOjSubmitDTO);
        // 更新题目提交量
        bmOjProblemDTO.setProblemSubNum(bmOjProblemDTO.getProblemSubNum() + 1);
        bmOjProblemService.update(bmOjProblemDTO);

        // 入队列
        Long submitId = bmOjSubmitDTO.getId();
        String uniqueId = SUBMIT_UNIQUE_ID_PREFIX + submitId;
        JudgeContext judgeContext = JudgeContext.builder()
                .uniqueId(uniqueId)
                .language(bmOjSubmitDTO.getLanguage())
                .code(codeInput)
                .problemId(problemId)
                .bmSubmitId(submitId)
                .submitType(SubmitType.SIMPLE)
                .build();

        RedisUtils.publish(RedisConstant.OJ_JUDGE_THE_TOPIC, judgeContext);

        // 封装数据返回
        BmOJSubmitOperateVo bmOJSubmitOperateVo = new BmOJSubmitOperateVo();
        bmOJSubmitOperateVo.setStatus(SubmitStatus.STATUS_PENDING);
        bmOJSubmitOperateVo.setUniqueId(uniqueId);
        return bmOJSubmitOperateVo;
    }

    /**
     * 操作测试运行
     */
    @Transactional(rollbackFor = Exception.class)
    public BmOJSubmitOperateVo submitTestOperate(BmOJSubmitOperateRequest request) {
        Long problemId = request.getProblemId();
        String codeInput = request.getCodeInput();

        // 校验题目
        BmOjProblemDTO bmOjProblemDTO = checkProblemExist(problemId);
        if (!ProblemType.OPERATION.equals(bmOjProblemDTO.getProblemType())) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "非操作题，提交方式有误");
        }

        // 校验测试用例是否充分
        List<BmOjCaseDTO> bmOjCaseDTOList = bmOjCaseService.selectByProblemIdForDto(problemId);
        if (CollectionUtils.isEmpty(bmOjCaseDTOList)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "操作题，测试用例不足");
        }

        // 运行代码
        String uniqueId = SUBMIT_TEST_UNIQUE_ID_PREFIX + IDGenerator.next();
        JudgeContext judgeContext = JudgeContext.builder()
                .uniqueId(uniqueId)
                .language(request.getLanguage())
                .code(codeInput)
                .problemId(problemId)
                .bmSubmitId(0L)
                .submitType(SubmitType.SIMPLE)
                .build();

        RedisUtils.publish(RedisConstant.OJ_JUDGE_THE_TOPIC, judgeContext);

        // 封装数据返回
        BmOJSubmitOperateVo bmOJSubmitOperateVo = new BmOJSubmitOperateVo();
        bmOJSubmitOperateVo.setStatus(SubmitStatus.STATUS_PENDING);
        bmOJSubmitOperateVo.setUniqueId(uniqueId);
        return bmOJSubmitOperateVo;
    }

    /**
     * 获取提交结果
     */
    public BmOJSubmitOperateVo submitRes(String submitId) {
        String redisKey = RedisConstant.OJ_JUDGE_PROBLEM_DETAIL + submitId;
        BmOJSubmitOperateVo bmOJSubmitOperateVo = RedisUtils.getCacheObject(redisKey);
        if (Objects.isNull(bmOJSubmitOperateVo)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "提交结果不存在");
        }

        if (Objects.nonNull(bmOJSubmitOperateVo.getErrorMsg())) {
            throw new EModeServiceException(ErrorCodeConstant.OJ_ERROR, bmOJSubmitOperateVo.getErrorMsg());
        }

        return bmOJSubmitOperateVo;
    }

    /**
     * 获取提交信息
     */
    @NotNull
    public static BmOjSubmitDTO getBmOjSubmitDTO(BmOJSubmitOperateRequest request, Long problemId, String codeInput) {
        BmOjSubmitDTO bmOjSubmitDTO = new BmOjSubmitDTO();
        bmOjSubmitDTO.setId(IDGenerator.next());
        LoginUser loginUser = LoginUtils.getLoginUser();
        bmOjSubmitDTO.setStuId(loginUser.getStudentId());
        bmOjSubmitDTO.setProblemId(problemId);
        bmOjSubmitDTO.setStatus(SubmitStatus.STATUS_PENDING);
        bmOjSubmitDTO.setOnlyRelationId(0L);
        bmOjSubmitDTO.setSubmitType(SubmitType.SIMPLE);
        bmOjSubmitDTO.setOptTime(request.getOptTime());
        bmOjSubmitDTO.setScore(0);
        bmOjSubmitDTO.setCodeInput(codeInput);
        bmOjSubmitDTO.setCodeOutput("");
        bmOjSubmitDTO.setLanguage(request.getLanguage());
        return bmOjSubmitDTO;
    }

    /**
     * 校验问题是否存在
     */
    @NotNull
    private BmOjProblemDTO checkProblemExist(Long problemId) {
        BmOjProblemDTO bmOjProblemDTO = bmOjProblemService.selectById(problemId);
        if (Objects.isNull(bmOjProblemDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "问题不存在");
        }
        return bmOjProblemDTO;
    }

    /**
     * 修改问题状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long problemId, YesOrNo problemStatus) {
        BmOjProblemDTO bmOjProblemDTO = bmOjProblemService.selectById(problemId);
        if (Objects.isNull(bmOjProblemDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "问题不存在");
        }
        bmOjProblemDTO.setProblemStatus(problemStatus);
        bmOjProblemService.update(bmOjProblemDTO);
    }

    /**
     * 获取问题题解
     */
    public List<BmOjProblemExplainVo> problemExplain(Long problemId) {
        List<BmOjProblemExplainDTO> bmOjProblemExplainDTOList = bmOjProblemExplainService.selectByProblemId(problemId);
        return BmOjProblemExplainStructMapper.INSTANCE.dtoList2VoList(bmOjProblemExplainDTOList);
    }

    /**
     * 获取语言模版
     */
    public BmOjLanguageTemplateVo languageTemplate(LanguageOj languageOj) {
        BmOjLanguageDTO bmOjLanguageDTO = bmOjLanguageService.selectByLanguage(CourseType.get(languageOj.getStringValue()));

        if (Objects.isNull(bmOjLanguageDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "语言模版不存在");
        }

        BmOjLanguageTemplateVo bmOjLanguageTemplateVo = new BmOjLanguageTemplateVo();
        bmOjLanguageTemplateVo.setTemplate(bmOjLanguageDTO.getTemplate());
        bmOjLanguageTemplateVo.setLanguage(languageOj);
        return bmOjLanguageTemplateVo;
    }

    /**
     * 获取所有语言模版
     */
    public List<BmOjLanguageTemplateVo> languageTemplateAll() {
        List<BmOjLanguageTemplateVo> bmOjLanguageTemplateVoList = new ArrayList<>();
        List<BmOjLanguageDTO> bmOjLanguageDTOList = bmOjLanguageService.selectAllTemplate();

        bmOjLanguageDTOList.forEach(bmOjLanguageDTO -> {
            BmOjLanguageTemplateVo bmOjLanguageTemplateVo = new BmOjLanguageTemplateVo();
            bmOjLanguageTemplateVo.setTemplate(bmOjLanguageDTO.getTemplate());
            bmOjLanguageTemplateVo.setLanguage(Objects.nonNull(bmOjLanguageDTO.getLanguage()) ? LanguageOj.get(bmOjLanguageDTO.getLanguage().getStringValue()) : LanguageOj.OTHER);
            bmOjLanguageTemplateVoList.add(bmOjLanguageTemplateVo);
        });
        return bmOjLanguageTemplateVoList;
    }

    /**
     * 获取首页信息
     */
    public BmOjIndexVo index() {
        Long studentId = LoginUtils.getLoginUser().getStudentId();

        long problemCount = bmOjProblemService.selectProblemCount();
        long submitCount = bmOjSubmitService.selectSubmitCount(studentId);
        long acRate = bmOjSubmitService.selectAcRate(studentId);
        long userScore = bmStuScoreService.selectUserScore(studentId);

        return BmOjIndexVo.builder().problemCount(problemCount)
                .submitCount(submitCount)
                .acRate(acRate)
                .userScore(userScore)
                .build();
    }
}
