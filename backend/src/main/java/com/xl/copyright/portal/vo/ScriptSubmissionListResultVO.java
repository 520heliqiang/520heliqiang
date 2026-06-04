package com.xl.copyright.portal.vo;

import lombok.Data;

import java.util.List;

@Data
public class ScriptSubmissionListResultVO {

    private Long total;

    private List<ScriptSubmissionListItemVO> records;

    private StatsVO stats;

    @Data
    public static class StatsVO {
        private Long all;
        private Long reviewing;
        private Long approved;
        private Long rejected;
    }
}
