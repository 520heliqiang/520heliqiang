package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 合同表
 */
@Data
@TableName("biz_contract")
public class BizContract implements Serializable {

    @TableId(value = "contract_id", type = IdType.AUTO)
    private Long contractId;

    /** 合同编号 */
    private String contractNo;

    private Long memberId;

    /** 合同类型 */
    private String contractType;

    /** 授权平台（多选逗号分隔）：1=乙方自有平台、2=乙方端原生平台、3=乙方转授权平台、4=其他 */
    private String authPlatform;

    /** 关联分成方案ID */
    private Long revenuePlanId;

    /** 签约备注（映射到 remark 列） */
    @TableField("remark")
    private String remarks;

    /** 合同金额 */
    private BigDecimal contractAmount;

    /** 合同状态：draft/pending_review/pending_sign/active/expired/rejected */
    private String contractStatus;

    /** e签宝签署流程ID */
    private String esignFlowId;

    /** 乙方（会员）签署状态：PENDING / SIGNED */
    private String esignStatusA;

    /** 甲方（平台）签署状态：PENDING / SIGNED */
    private String esignStatusB;

    /** 已签署合同文件URL */
    @TableField("contract_url")
    private String contractUrl;

    /** 合同开始日期 */
    private LocalDate startDate;

    /** 合同结束日期 */
    private LocalDate endDate;

    /** 发票类型：1-增值税专用；2-增值税普通 */
    private String invoiceType;

    /** 发票税点：3 或 6 */
    private Integer invoiceTaxRate;

    /** 签约主体类型：personal-个人/enterprise-企业 */
    private String signingSubject;

    @TableLogic(value = "0", delval = "1")
    private String delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
