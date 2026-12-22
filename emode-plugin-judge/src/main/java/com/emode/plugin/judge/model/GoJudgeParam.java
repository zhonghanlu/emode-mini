package com.emode.plugin.judge.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * go-judge /run 请求参数
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GoJudgeParam {

    private List<String> args;

    private List<String> env;

    private Object files;

    private Long cpuLimit;

    private Long memoryLimit;

    private Long procLimit;

    private Map<String, Map<String, String>> copyIn;

    private List<String> copyOut;

    private List<String> copyOutCached;

    @Data
    public static class Files {
        private String name;
        private String max;
    }
}
