package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 合同详情 VO
 */
@Data
public class ContractDetailVO {

    private Long contractId;
    private String contractNo;
    private String contractType;
    private Long dramaId;
    private String dramaTitle;

    /** 授权类型：exclusive/non_exclusive/buyout/joint */
    private String authType;
    /** 授权性质：1-独占授权；2-排他授权；3-普通授权 */
    private Integer authNature;
    /** 授权平台（多选逗号分隔）：1=乙方自有平台、2=乙方端原生平台、3=乙方转授权平台、4=其他 */
    private String authPlatform;
    /** 授权平台-其他说明 */
    private String authPlatformOther;
    /** 授权地域 */
    private String authTerritory;
    /** 授权地域-其他说明 */
    private String authTerritoryOther;
    /** 授权语种 */
    private String authLanguage;
    /** 授权语种-其他说明 */
    private String authLanguageOther;
    /** 付款方式 */
    private String paymentMethod;
    /** 付款天数 */
    private Integer paymentDays;
    /** 结算单提供日期 */
    private Integer statementDays;
    /** 署名要求 */
    private String bylineRequirement;
    /** 签约备注 */
    private String remarks;

    /** 授权年限 */
    private Integer authPeriodYears;

    /** 合同开始日期 */
    private LocalDate startDate;

    /** 合同结束日期 */
    private LocalDate endDate;

    /** 结算周期 */
    private String settlementCycle;

    /** 合同文件地址 */
    private String contractUrl;

    /** 剧本字数 */
    private Integer scriptWordCount;

    /** 总集数 */
    private Integer totalEpisodes;
    /** 作品类型：1-剧本；2-小说 */
    private Integer workType;
    /** 剧本类型：1-真人剧 2-AI漫剧 3-AI真人剧 */
    private Integer scriptType;
    /** 男女频：1-男频 2-女频 3-男女通用 */
    private Integer genderTarget;

    /** 转授权权利：1-含转授权权利；2-不含转授权权利 */
    private Integer subLicenseRight;

    /** 维权权利：1-含维权权利；2-不含维权权利 */
    private Integer rightsProtection;

    /** 关联分成方案ID */
    private Long revenuePlanId;
    /** 分成方案名称 */
    private String planName;
    /** 分成方式：net_profit/gross_profit/ladder */
    private String shareMethod;
    /** 分成比例（%） */
    private BigDecimal shareRatio;
    /** 策略类型：paid/free/paid_free */
    private String strategyType;

    private BigDecimal contractAmount;

    /** 发票类型：1-增值税专用；2-增值税普通 */
    private String invoiceType;

    /** 发票税点：3 或 6 */
    private Integer invoiceTaxRate;

    /** 签约主体类型：personal-个人/enterprise-企业 */
    private String signingSubject;

    /** 合同状态 */
    private String contractStatus;

    /** 最新平台审核结果：approved-通过 rejected-驳回 */
    private String reviewResult;

    /** 最新平台审核备注 */
    private String reviewNotes;

    /** 最新平台审核人 */
    private String reviewer;

    /** 最新平台审核时间 */
    private LocalDateTime reviewTime;

    /** 乙方（会员）签署状态：PENDING / SIGNED */
    private String esignStatusA;

    /** 甲方（平台）签署状态：PENDING / SIGNED */
    private String esignStatusB;

    /** 甲方（门户端会员）签署时间，毫秒时间戳，来自 biz_esign_sign_log.operate_time_ms */
    private Long signTimestampA;

    /** 乙方（平台方）签署时间，毫秒时间戳，来自 biz_esign_sign_log.operate_time_ms */
    private Long signTimestampB;

    private LocalDateTime createTime;
}
