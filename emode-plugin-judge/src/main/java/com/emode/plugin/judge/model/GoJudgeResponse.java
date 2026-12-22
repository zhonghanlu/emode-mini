package com.emode.plugin.judge.model;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * go-judge /run 响应
 */
@Data
public class GoJudgeResponse {

    private String status;

    private String error;

    private String exitStatus;

    private long time;

    private long memory;

    private long runTime;

    private Files files;

    private Map<String, String> fileIds;

    private List<Object> fileError;

    @Data
    public static class Files {
        private String stderr;
        private String stdout;
    }
}
