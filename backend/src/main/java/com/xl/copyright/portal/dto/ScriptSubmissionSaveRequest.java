package com.xl.copyright.portal.dto;

import lombok.Data;

import java.util.List;

@Data
public class ScriptSubmissionSaveRequest {

    private Long scriptId;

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

    private String remark;

    private List<FileItem> files;

    @Data
    public static class FileItem {
        private Long fileId;
        private Integer fileType;
        private Integer attachmentType;
        private String displayName;
        private String fileName;
        private String fileUrl;
        private String fileExt;
        private Long fileSize;
        private Integer pageCount;
        private Integer sortNo;
        private String remark;
    }
}
