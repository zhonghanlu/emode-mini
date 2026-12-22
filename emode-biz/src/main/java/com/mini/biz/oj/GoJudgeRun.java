package com.mini.biz.oj;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.mini.common.constant.ErrorCodeConstant;
import com.mini.common.enums.GoJudgeEnum;
import com.mini.common.enums.str.SubmitStatus;
import com.mini.common.exception.service.EModeServiceException;
import com.mini.common.utils.http.HttpClientUtil;
import com.mini.common.utils.http.HttpUtil;
import com.mini.common.utils.str.StrUtil;
import com.mini.oj.judge.param.ConsoleOutput;
import com.mini.oj.judge.param.JudgeContext;
import com.mini.oj.judge.param.JudgeParam;
import com.mini.oj.judge.param.JudgeResponse;
import com.mini.oj.service.BmOjLanguageService;
import com.mini.pc.service.BmOjCaseService;
import com.mini.pc.service.BmOjSubmitService;
import com.mini.pojo.model.dto.pc.BmOjCaseDTO;
import com.mini.pojo.model.dto.pc.BmOjLanguageDTO;
import com.mini.pojo.model.dto.pc.BmOjSubmitDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 编程题目调用go-judge 进行判题
 *
 * @author zhonghanlu
 * @date 2025年4月27日14:13:12
 * @description: 严重耦合，需要重构拆分 TODO
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GoJudgeRun {

    private final BmOjLanguageService bmOjLanguageService;

    private final BmOjCaseService bmOjCaseService;

    private final BmOjSubmitService bmOjSubmitService;

    protected static final Map<String, SubmitStatus> RESULT_MAP_STATUS = new HashMap<>();

    @Value("${go-judge.url}")
    private String goJudgeUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    static {
        RESULT_MAP_STATUS.put("Time Limit Exceeded", SubmitStatus.STATUS_TIME_LIMIT_EXCEEDED);
        RESULT_MAP_STATUS.put("Memory Limit Exceeded", SubmitStatus.STATUS_MEMORY_LIMIT_EXCEEDED);
        RESULT_MAP_STATUS.put("Output Limit Exceeded", SubmitStatus.STATUS_RUNTIME_ERROR);
        RESULT_MAP_STATUS.put("Accepted", SubmitStatus.STATUS_ACCEPTED);
        RESULT_MAP_STATUS.put("Nonzero Exit Status", SubmitStatus.STATUS_RUNTIME_ERROR);
        RESULT_MAP_STATUS.put("Internal Error", SubmitStatus.STATUS_SYSTEM_ERROR);
        RESULT_MAP_STATUS.put("File Error", SubmitStatus.STATUS_SYSTEM_ERROR);
        RESULT_MAP_STATUS.put("Signalled", SubmitStatus.STATUS_RUNTIME_ERROR);
    }

    /**
     * 编译 -》 运行 -》 删除
     */
    public List<String> run(JudgeContext judgeContext) {
        List<String> outCaseList = null;
        String execId = null;
        try {
            // 编译
            execId = compile(judgeContext);

            // 执行代码
            outCaseList = exec(judgeContext, execId);

        } catch (Exception e) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "判题失败:" + e.getMessage());
        } finally {
            if (StringUtils.isNotBlank(execId)) {
                // 删除执行文件
                delete(execId);
            }
        }
        return outCaseList;
    }


    /**
     * 编译
     */
    private String compile(JudgeContext judgeContext) throws JsonProcessingException {
        Long bmSubmitId = judgeContext.getBmSubmitId();

        // 获取提交信息 可能为空 为测试运行时，此值为空
        BmOjSubmitDTO bmOjSubmitDTO = bmOjSubmitService.selectById(bmSubmitId);

        // 获取语言编译运行信息
        BmOjLanguageDTO bmOjLanguageDTO = bmOjLanguageService.selectByLanguage(judgeContext.getLanguage());
        if (Objects.isNull(bmOjLanguageDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前语言不存在");
        }

        // 构建编译环境参数
        Map<String, List<JudgeParam>> paramMap = new HashMap<>();
        JudgeParam judgeParam = buildCompileParam(judgeContext, bmOjLanguageDTO);
        paramMap.put("cmd", Collections.singletonList(judgeParam));
        String compileRequest = objectMapper.writeValueAsString(paramMap);
        log.info("compile request : {}", compileRequest);

        // 请求远程go-judge 进行编译
        String result = HttpClientUtil.doPostJson(goJudgeUrl + "/run", compileRequest);

        CollectionType responseType = objectMapper.getTypeFactory().constructCollectionType(ArrayList.class, JudgeResponse.class);
        List<JudgeResponse> judgeResponseList = objectMapper.readValue(result, responseType);
        JudgeResponse judgeResponse = judgeResponseList.get(0);
        log.info("compiling response : {} ", judgeResponse);

        // 处理状态值
        buildSubmitStatus(judgeResponse, bmOjSubmitDTO, GoJudgeEnum.COMPILE);

        Map<String, String> fileIds = judgeResponse.getFileIds();
        return fileIds.get(bmOjLanguageDTO.getCopyOutCached());
    }

    /**
     * 执行
     */
    private List<String> exec(JudgeContext judgeContext, String execId) throws JsonProcessingException {
        List<JudgeParam> judgeParamList = new ArrayList<>();
        Map<String, List<JudgeParam>> cmdMap = new HashMap<>();

        // 获取提交信息
        BmOjSubmitDTO bmOjSubmitDTO = bmOjSubmitService.selectById(judgeContext.getBmSubmitId());

        // 获取问题用例
        List<BmOjCaseDTO> bmOjCaseDTOList = bmOjCaseService.selectByProblemIdForDto(judgeContext.getProblemId());
        bmOjCaseDTOList = bmOjCaseDTOList.stream().filter(eCase -> StringUtils.isNotBlank(eCase.getInputCase())
                && StringUtils.isNotBlank(eCase.getOutputCase())
        ).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(bmOjCaseDTOList)) {
            throw new EModeServiceException(ErrorCodeConstant.OJ_RUN_ERROR, "运行失败,当前题目暂无测试用例或测试用例有误。");
        }

        // 获取语言编译运行信息
        BmOjLanguageDTO bmOjLanguageDTO = bmOjLanguageService.selectByLanguage(judgeContext.getLanguage());
        if (Objects.isNull(bmOjLanguageDTO)) {
            throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, "当前语言不存在");
        }

        // 构建执行参数
        bmOjCaseDTOList.forEach(eCase -> {
            JudgeParam judgeParam = buildRunParam(bmOjLanguageDTO, execId, eCase.getInputCase());
            judgeParamList.add(judgeParam);
        });
        cmdMap.put("cmd", judgeParamList);
        String runRequest = objectMapper.writeValueAsString(cmdMap);
        log.info("run exec request : {}", runRequest);

        // 调用远程go-judge 进行执行
        String runResponse = HttpUtil.post(goJudgeUrl + "/run", runRequest);

        CollectionType responseType = objectMapper.getTypeFactory().constructCollectionType(ArrayList.class, JudgeResponse.class);
        List<JudgeResponse> judgeResponseList = objectMapper.readValue(runResponse, responseType);
        JudgeResponse judgeResponse = judgeResponseList.get(0);
        log.info("run exec response : {} ", judgeResponse);

        // 处理状态值
        buildSubmitStatus(judgeResponse, bmOjSubmitDTO, GoJudgeEnum.RUNTIME);

        // 处理实际运行时长与内存耗时
        handlerBmOjSubmitDTO(judgeResponseList, bmOjSubmitDTO);

        return judgeResponseList.stream()
                .map(JudgeResponse::getFiles)
                .collect(Collectors.toList())
                .stream()
                .map(e -> StrUtil.removeLastNewLine(e.getStdout()))
                .collect(Collectors.toList());
    }

    /**
     * 处理实际运行时长与内存耗时
     *
     * @param judgeResponseList go-judge返回
     * @param bmOjSubmitDTO     提交信息
     */
    private void handlerBmOjSubmitDTO(List<JudgeResponse> judgeResponseList, BmOjSubmitDTO bmOjSubmitDTO) {
        if (CollectionUtils.isEmpty(judgeResponseList) || Objects.isNull(bmOjSubmitDTO)) {
            return;
        }

        List<JudgeResponse> acceptedList = judgeResponseList.stream()
                .filter(judgeResponse -> judgeResponse.getStatus().equals("Accepted"))
                .collect(Collectors.toList());

        int size = acceptedList.size();

        // 实际运行时间 纳秒
        long time = acceptedList.stream().mapToLong(JudgeResponse::getTime).sum();

        // 运行内存 字节
        long memory = acceptedList.stream().mapToLong(JudgeResponse::getMemory).sum();

        // 平均时间
        long avgTime = time / size;
        // 纳秒转毫秒
        long avgTimeMillis = avgTime / 1_000_000L;
        bmOjSubmitDTO.setOptTime(avgTimeMillis);

        // 平均内存
        long avgMemory = memory / size;
        // 字节转KB
        long avgMemoryKB = avgMemory / 1024L;
        bmOjSubmitDTO.setOptMemory(avgMemoryKB);

        // 更新
        bmOjSubmitService.updateById(bmOjSubmitDTO);
    }

    /**
     * 构建提交状态
     *
     * @param judgeResponse go-judge返回
     * @param bmOjSubmitDTO 提交信息 可能为空 为测试运行时，此值为空
     * @param goJudgeEnum   编译活运行
     */
    private void buildSubmitStatus(JudgeResponse judgeResponse, BmOjSubmitDTO bmOjSubmitDTO, GoJudgeEnum goJudgeEnum) {
        // 处理状态值
        SubmitStatus submitStatus = RESULT_MAP_STATUS.get(judgeResponse.getStatus());
        String stderr = judgeResponse.getFiles().getStderr();

        // 修改状态值
        if (Objects.nonNull(bmOjSubmitDTO)) {
            bmOjSubmitDTO.setStatus(submitStatus);
            bmOjSubmitService.updateById(bmOjSubmitDTO);
        }

        // 抛异常
        if (StringUtils.isNotBlank(stderr)) {
            // 将编译异常抛出
            switch (goJudgeEnum) {
                case COMPILE:
                    throw new EModeServiceException(ErrorCodeConstant.OJ_COMPILE_ERROR, "编译失败" + stderr);
                case RUNTIME:
                    throw new EModeServiceException(ErrorCodeConstant.OJ_RUN_ERROR, "运行失败" + stderr);
                default:
                    throw new EModeServiceException(ErrorCodeConstant.BUSINESS_ERROR, stderr);
            }
        }
    }

    /**
     * 删除执行文件
     */
    private void delete(String execId) {
        HttpUtil.get(goJudgeUrl + "/file/" + execId);
//        log.info("file delete back result: {}", res);
    }

    /**
     * 根据各种语言构建编译参数
     */
    private JudgeParam buildCompileParam(JudgeContext judgeContext, BmOjLanguageDTO bmOjLanguageDTO) {
        Map<String, Map<String, String>> copyIn = new HashMap<>();

        Map<String, String> code = new HashMap<>();
        code.put("content", judgeContext.getCode());
        copyIn.put(bmOjLanguageDTO.getCompileCopyIn(), code);

        List<Object> consoleOutput = getConsoleOutput("");

        return JudgeParam.builder()
                .args(Arrays.asList(bmOjLanguageDTO.getCompileArgs().split("@")))
                .env(Arrays.asList(bmOjLanguageDTO.getCompileEnv().split(",")))
                .files(consoleOutput).cpuLimit(10000000000L)
                .memoryLimit(104857600L)
                .procLimit(50L)
                .copyIn(copyIn)
                .copyOut(Arrays.asList("stdout", "stderr"))
                .copyOutCached(Collections.singletonList(bmOjLanguageDTO.getCopyOutCached())).build();
    }

    private static List<Object> getConsoleOutput(String content) {
        ConsoleOutput output = new ConsoleOutput();
        output.setContent(content);
        ConsoleOutput.StreamInfo streamInfo = new ConsoleOutput.StreamInfo();
        streamInfo.setName("stdout");
        streamInfo.setMax(10240);
        ConsoleOutput.StreamInfo streamInfo1 = new ConsoleOutput.StreamInfo();
        streamInfo1.setName("stderr");
        streamInfo1.setMax(10240);
        return new ArrayList<>(Arrays.asList(output, streamInfo, streamInfo1));
    }

    /**
     * 根据各种语言构建执行参数
     */
    private JudgeParam buildRunParam(BmOjLanguageDTO bmOjLanguageDTO, String execId, String inputCase) {
        Map<String, Map<String, String>> copyIn = new HashMap<>();

        Map<String, String> execCode = new HashMap<>();
        execCode.put("fileId", execId);
        copyIn.put(bmOjLanguageDTO.getRunCopyIn(), execCode);

        List<Object> consoleOutput = getConsoleOutput(inputCase);

        return JudgeParam.builder()
                .args(Arrays.asList(bmOjLanguageDTO.getRunArgs().split(",")))
                .env(Arrays.asList(bmOjLanguageDTO.getRunEnv().split(",")))
                .files(consoleOutput)
                .cpuLimit(10000000000L)
                .memoryLimit(104857600L)
                .procLimit(50L)
                .copyIn(copyIn)
                .build();
    }
}
