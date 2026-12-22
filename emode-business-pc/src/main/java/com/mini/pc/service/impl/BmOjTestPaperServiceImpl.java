package com.mini.pc.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.constant.LastSql;
import com.mini.common.enums.number.Delete;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.mybatis.CommonMybatisUtil;
import com.mini.common.utils.webmvc.IDGenerator;
import com.mini.pc.mapper.BmOjCaseMapper;
import com.mini.pc.mapper.BmOjCategoryMapper;
import com.mini.pc.mapper.BmOjSubmitMapper;
import com.mini.pc.mapper.BmOjTestPaperMapper;
import com.mini.pc.service.BmOjLabelService;
import com.mini.pc.service.BmOjTestPaperService;
import com.mini.pc.service.BmOjTpLabelService;
import com.mini.pojo.entity.pc.BmOjCase;
import com.mini.pojo.entity.pc.BmOjCategory;
import com.mini.pojo.entity.pc.BmOjTestPaper;
import com.mini.pojo.entity.pc.BmOjTpLabel;
import com.mini.pojo.mapper.pc.BmOjCaseStructMapper;
import com.mini.pojo.mapper.pc.BmOjTestPaperStructMapper;
import com.mini.pojo.model.dto.pc.*;
import com.mini.pojo.model.edit.pc.BmOjTestPaperEdit;
import com.mini.pojo.model.query.pc.BmOjHomeworkQuery;
import com.mini.pojo.model.query.pc.BmOjTestPaperQuery;
import com.mini.pojo.model.vo.operate.BmOjHomeworkHomeVo;
import com.mini.pojo.model.vo.pc.BmOjTestPaperSelfVo;
import com.mini.pojo.model.vo.pc.BmOjTpItemDetailVo;
import com.mini.pojo.model.vo.pc.OperationProblemPaperVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 试卷表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2025-04-17
 */
@Service
@RequiredArgsConstructor
public class BmOjTestPaperServiceImpl extends ServiceImpl<BmOjTestPaperMapper, BmOjTestPaper> implements BmOjTestPaperService {

    private final BmOjTestPaperMapper bmOjTestPaperMapper;

    private final BmOjCategoryMapper bmOjCategoryMapper;

    private final BmOjLabelService bmOjLabelService;

    private final BmOjTpLabelService bmOjTpLabelService;

    private final BmOjSubmitMapper bmOjSubmitMapper;

    private final BmOjCaseMapper bmOjCaseMapper;

    @Override
    public void add(BmOjTestPaperDTO bmOjTestPaperDTO) {
        BmOjTestPaper bmOjTestPaper = BmOjTestPaperStructMapper.INSTANCE.dto2Entity(bmOjTestPaperDTO);

        if (Objects.isNull(bmOjTestPaper.getId())) {
            bmOjTestPaper.setId(IDGenerator.next());
        }

        bmOjTestPaper.setDelFlag(Delete.NO);
        int b = bmOjTestPaperMapper.insert(bmOjTestPaper);
        if (b <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "新增失败");
        }

    }

    @Override
    public IPage<BmOjTestPaperDTO> selectPage(BmOjTestPaperQuery query) {
        return bmOjTestPaperMapper.page(query, query.build());
    }

    @Override
    public void update(BmOjTestPaperEdit edit) {
        BmOjTestPaper paper = getBmOjTestPaper(edit.getId());

        // 处理分类
        Long tpCategoryId = edit.getTpCategoryId();
        BmOjCategory bmOjCategory = bmOjCategoryMapper.selectById(tpCategoryId);
        if (Objects.isNull(bmOjCategory)) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "分类不存在");
        }
        paper.setTpCategoryId(bmOjCategory.getId());
        paper.setTpCategoryName(bmOjCategory.getCategoryName());
        paper.setTpCategoryAncestors(bmOjCategory.getAncestors() + "," + bmOjCategory.getId());

        // 删除之前所有标签关联
        bmOjTpLabelService.delByTpId(edit.getId());

        // 处理标签信息
        List<Long> labelIdList = edit.getLabelIdList();
        Map<Long, BmOjLabelDTO> bmOjLabelDTOMap = bmOjLabelService.selectMapByIdList(labelIdList);
        List<BmOjTpLabel> bmOjTpLabelList = new ArrayList<>();
        labelIdList.forEach(labelId -> {
            BmOjTpLabel bmOjTpLabel = new BmOjTpLabel();
            bmOjTpLabel.setId(IDGenerator.next());
            bmOjTpLabel.setTpId(paper.getId());
            bmOjTpLabel.setLabelId(labelId);
            BmOjLabelDTO bmOjLabelDTO = bmOjLabelDTOMap.get(labelId);
            if (Objects.nonNull(bmOjLabelDTO)) {
                bmOjTpLabel.setLabelName(bmOjLabelDTO.getLabelName());
            }
            bmOjTpLabelList.add(bmOjTpLabel);
        });
        bmOjTpLabelService.batchSave(bmOjTpLabelList);

        int i = bmOjTestPaperMapper.updateById(paper);
        if (i <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "更新失败");
        }
    }

    @Override
    public void del(Long paperId) {
        BmOjTestPaper paper = getBmOjTestPaper(paperId);

        paper.setDelFlag(Delete.YES);
        int i = bmOjTestPaperMapper.updateById(paper);
        if (i <= 0) {
            throw new EModeServiceException(ErrorCodeConstant.DB_ERROR, "删除失败");
        }
    }

    @Override
    public BmOjTestPaperProblemDTO selectPaperProblemDetail(Long paperId) {
        BmOjTestPaperProblemDTO bmOjTestPaperProblemDTO = bmOjTestPaperMapper.selectPaperProblemDetail(paperId);

        // 查询分类名称和标签名称
        BmOjTestPaperProblemDTO categoryLabelDTO = bmOjTestPaperMapper.selectPaperCategoryLabel(paperId);
        bmOjTestPaperProblemDTO.setTpCategoryId(categoryLabelDTO.getTpCategoryId());
        bmOjTestPaperProblemDTO.setTpCategoryName(categoryLabelDTO.getTpCategoryName());
        bmOjTestPaperProblemDTO.setTpLabelList(categoryLabelDTO.getTpLabelList());
        return bmOjTestPaperProblemDTO;
    }

    @Override
    public BmOjTpItemDetailVo selectPaperOperation(List<Long> problemIdList) {
        BmOjTpItemDetailVo bmOjTpItemDetailVo = bmOjTestPaperMapper.selectPaperOperation(problemIdList);
        // 赋值caseList
//        evaluationCaseList(bmOjTpItemDetailVo);
        return bmOjTpItemDetailVo;
    }

    /**
     * 操作题的caseList
     *
     * @param bmOjTpItemDetailVo 题目详情
     */
    private void evaluationCaseList(BmOjTpItemDetailVo bmOjTpItemDetailVo) {
        List<OperationProblemPaperVo> operationProblemPaperVoList = bmOjTpItemDetailVo.getOperationProblemPaperVoList();
        // 赋值caseList
        if (CollectionUtils.isNotEmpty(operationProblemPaperVoList)) {
            List<Long> opIdList = operationProblemPaperVoList.stream()
                    .map(OperationProblemPaperVo::getProblemId)
                    .collect(Collectors.toList());

            LambdaQueryWrapper<BmOjCase> queryWrapper = Wrappers.lambdaQuery(BmOjCase.class);
            queryWrapper.in(BmOjCase::getProblemId, opIdList);
            List<BmOjCase> bmOjCaseList = bmOjCaseMapper.selectList(queryWrapper);

            // 分组，每个case集合最多为5个
            Map<Long, List<BmOjCase>> bmOjCaseMap = bmOjCaseList.stream()
                    .collect(Collectors.groupingBy(BmOjCase::getProblemId,
                            Collectors.collectingAndThen(
                                    Collectors.toList(),
                                    list -> list.stream().limit(5)
                                            .collect(Collectors.toList())
                            )));

            operationProblemPaperVoList.forEach(operationProblemPaperVo -> {
                List<BmOjCase> bmOjCaseList1 = bmOjCaseMap.get(operationProblemPaperVo.getProblemId());
                if (CollectionUtils.isNotEmpty(bmOjCaseList1)) {
                    operationProblemPaperVo.setBmOjCaseDetailVoList(BmOjCaseStructMapper.INSTANCE.entityList2DetailList(bmOjCaseList1));
                }
            });
        }
        bmOjTpItemDetailVo.setOperationProblemPaperVoList(operationProblemPaperVoList);
    }

    @Override
    public List<BmOjTpItemDetailVo> selectPaperSimple(List<Long> problemIdList) {
        return bmOjTestPaperMapper.selectPaperSimple(problemIdList);
    }

    @Override
    public BmOjTestPaperDTO selectById(Long paperId) {
        LambdaQueryWrapper<BmOjTestPaper> wrapper = Wrappers.lambdaQuery(BmOjTestPaper.class);
        wrapper.eq(BmOjTestPaper::getId, paperId)
                .last(LastSql.LIMIT_ONE);
        return BmOjTestPaperStructMapper.INSTANCE.entity2Dto(bmOjTestPaperMapper.selectOne(wrapper));
    }

    @Override
    public int selectSumScoreById(Long paperId) {
        return bmOjTestPaperMapper.selectSumScoreById(paperId);
    }

    @Override
    public IPage<BmOjTestPaperSelfVo> selectBySelf(Long studentId, BmOjHomeworkQuery query) {
        IPage<BmOjTestPaperSelfVo> bmOjTestPaperSelfVoIPage = bmOjTestPaperMapper.selectBySelf(studentId, query, query.build());
        List<BmOjTestPaperSelfVo> records = bmOjTestPaperSelfVoIPage.getRecords();

        // 获取唯一关联主键id
        List<Long> relationIdList = records.stream().map(BmOjTestPaperSelfVo::getId).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(relationIdList)) {
            // 获取所有提交分数，map key唯一主键id value总分
            List<BmOjSubmitScoreDTO> bmOjSubmitScoreDTOList = bmOjSubmitMapper.selectScoreByRelationIdList(relationIdList);
            // 手动聚合
            Map<Long, Integer> scoreMap = bmOjSubmitScoreDTOList.stream()
                    .collect(Collectors.groupingBy(BmOjSubmitScoreDTO::getOnlyRelationId,
                            Collectors.summingInt(BmOjSubmitScoreDTO::getScore)));

            // 填充每张作业已经完成的数量
            List<BmOjSubmitFinishCountDTO> bmOjSubmitFinishCountDTOList = bmOjSubmitMapper.selectFinishCountByRelationIdList(studentId,relationIdList);
            // 聚合
            Map<Long, Integer> finishMap = bmOjSubmitFinishCountDTOList.stream()
                    .collect(Collectors.groupingBy(BmOjSubmitFinishCountDTO::getOnlyRelationId,
                            Collectors.summingInt(BmOjSubmitFinishCountDTO::getProblemCountFinish)));

            // 填充
            records.forEach(item -> {
                item.setScore(0);
                if (scoreMap.containsKey(item.getId())) {
                    item.setScore(scoreMap.get(item.getId()));
                }
                item.setProblemCountFinish(0);
                if (finishMap.containsKey(item.getId())) {
                    item.setProblemCountFinish(finishMap.get(item.getId()));
                }
            });
        }
        bmOjTestPaperSelfVoIPage.setRecords(records);
        return bmOjTestPaperSelfVoIPage;
    }

    @Override
    public Integer selectWorkCount() {
        LambdaQueryWrapper<BmOjTestPaper> wrapper = Wrappers.lambdaQuery(BmOjTestPaper.class);
        wrapper.eq(BmOjTestPaper::getDelFlag, Delete.NO);
        Long count = bmOjTestPaperMapper.selectCount(wrapper);
        return count.intValue();
    }

    @Override
    public List<BmOjHomeworkHomeVo> selectByTeacherId(Long teacherId) {
        return bmOjTestPaperMapper.selectByTeacherId(teacherId);
    }

    @NotNull
    private BmOjTestPaper getBmOjTestPaper(Long edit) {
        BmOjTestPaper paper = CommonMybatisUtil.getById(edit, bmOjTestPaperMapper);
        if (Objects.isNull(paper)) {
            throw new EModeServiceException(ErrorCodeConstant.PARAM_ERROR, "当前试卷数据不存在");
        }
        return paper;
    }
}
