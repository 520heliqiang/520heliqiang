package com.xl.copyright.portal.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ScriptSubmissionDetailVO {

    private Long scriptId;

    private String scriptCode;

    private String videoProjectId;

    private Long contractId;

    private String scriptName;

    private Integer submissionLength;

    private Integer workType;

    private Integer scriptType;

    private Integer authMode;

    private String authType;

    private Integer scriptWordCount;

    private String scriptIntro;

    private String authorName;

    private String authorPenName;

    private String authorIdNumber;

    private Integer totalEpisodes;

    private Integer genderTarget;

    private Integer themeType;

    private Integer authNature;

    private Integer subLicenseRight;

    private Integer rightsProtection;

    private Integer submitStatus;

    private String auditOpinion;

    private String rejectDetails;

    private String auditStatus;

    private String auditStatusText;

    private String signStatus;

    private String signStatusText;

    private Integer currentStep;

    private Boolean editable;

    private String remark;

    private Integer latestMainVersion;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private List<ScriptSubmissionFileVO> files;
}
