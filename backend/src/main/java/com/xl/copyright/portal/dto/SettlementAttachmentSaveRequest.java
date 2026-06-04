package com.xl.copyright.portal.dto;

import lombok.Data;

import java.util.List;

@Data
public class SettlementAttachmentSaveRequest {

    private List<FileItem> receiptFiles;

    private List<FileItem> documentFiles;

    @Data
    public static class FileItem {
        private String fileName;
        private Long fileSize;
        private String fileType;
        private String ossUrl;
        private String remark;
    }
}
