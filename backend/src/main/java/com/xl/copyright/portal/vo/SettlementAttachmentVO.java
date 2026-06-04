package com.xl.copyright.portal.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SettlementAttachmentVO {

    private Long attachmentId;

    private Long settlementId;

    private String attachmentType;

    private String fileName;

    private Long fileSize;

    private String fileType;

    private String ossUrl;

    private String remark;

    private LocalDateTime createTime;
}
