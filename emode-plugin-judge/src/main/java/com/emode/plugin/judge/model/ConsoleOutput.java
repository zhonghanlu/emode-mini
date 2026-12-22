package com.emode.plugin.judge.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class ConsoleOutput {

    private String content;

    @Data
    public static class StreamInfo {
        private String name;
        private int max;
    }
}
