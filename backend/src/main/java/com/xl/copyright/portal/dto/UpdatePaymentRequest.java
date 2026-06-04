package com.xl.copyright.portal.dto;

import lombok.Data;

@Data
public class UpdatePaymentRequest {

    /** 主体类型：personal / enterprise */
    private String entityType;

    /** 收款方式：bank / alipay / wechat */
    private String accountType;

    private String bankName;

    private String branchName;

    private String accountName;

    private String accountNumber;

    private String taxpayerType;

    private String invoiceType;
}
