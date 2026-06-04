package com.xl.copyright.portal.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ScriptSubmissionListItemVO {

    private Long scriptId;

    private Long contractId;

    private String scriptCode;

    private String scriptName;

    private Integer totalEpisodes;

    private Integer submitStatus;

    private String auditStatus;

    private String auditStatusText;

    private String signStatus;

    private String signStatusText;

    private Integer latestMainVersion;

    private LocalDateTime createTime;
}
