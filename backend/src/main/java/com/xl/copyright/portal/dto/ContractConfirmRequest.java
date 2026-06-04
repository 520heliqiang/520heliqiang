package com.xl.copyright.portal.dto;

import lombok.Data;

/**
 * 合同信息确认请求（pending_confirm_a → pending_confirm_b）
 */
@Data
public class ContractConfirmRequest {

    /** 签约主体类型：personal-个人/enterprise-企业 */
    private String signingSubject;

    /** 发票类型：1-增值税专用；2-增值税普通 */
    private String invoiceType;

    /** 发票税点：1、3 或 6 */
    private Integer invoiceTaxRate;

    /** 签约备注 */
    private String remarks;
}
