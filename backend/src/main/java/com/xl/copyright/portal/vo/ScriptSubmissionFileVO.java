package com.xl.copyright.portal.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ScriptSubmissionFileVO {

    private Long fileId;

    private Integer fileType;

    private Integer attachmentType;

    private Integer versionNo;

    private Integer isCurrent;

    private String displayName;

    private String fileName;

    private String fileUrl;

    private String fileExt;

    private Long fileSize;

    private Integer pageCount;

    private Integer uploadStatus;

    private Integer uploadProgress;

    private Integer sortNo;

    private String remark;

    private String aiRequestId;

    private Integer aiReviewStatus;

    private String aiReviewMessage;

    private String aiReviewResult;

    private LocalDateTime aiSubmitTime;

    private LocalDateTime aiLastQueryTime;

    private LocalDateTime aiResultTime;
}
