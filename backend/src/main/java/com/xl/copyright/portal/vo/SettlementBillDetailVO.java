package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class SettlementBillDetailVO {
    private Long settlementId;
    private Long memberId;
    private Long dramaId;
    private Long contractId;
    private String projectId;
    private String settlementNo;
    private String dramaTitle;
    private String contractNo;
    private String contractType;
    private String contentType;
    private String authType;
    private String settlementPeriod;
    /** 付费流水 */
    private BigDecimal paidRevenue;
    /** 免费流水 */
    private BigDecimal freeRevenue;
    /** 总流水 */
    private BigDecimal totalRevenue;
    /** 端原生收入（不含红果） */
    private BigDecimal nativeRevenue;
    /** 红果收入 */
    private BigDecimal hongguoRevenue;
    /** 小程序免费收入 */
    private BigDecimal miniAppFreeRevenue;
    /** 小程序付费收入 */
    private BigDecimal miniAppPaidRevenue;
    /** 拼多多结算收入 */
    private BigDecimal pddSettleRevenue;
    /** 累计流水 */
    private BigDecimal cumulativeRevenue;
    /** 投流成本总计 */
    private BigDecimal totalCost;
    /** 带宽成本 */
    private BigDecimal bandwidthCost;
    /** 服务费 */
    private BigDecimal serviceFee;
    /** 端原生服务费 */
    private BigDecimal nativeServiceFee;
    /** 固定成本总计 */
    private BigDecimal fixedCost;
    /** 分账基数 */
    private BigDecimal shareBase;
    /** 运营成本 */
    private BigDecimal operationCost;
    /** 本月合作收益/净利润 */
    private BigDecimal cooperationProfit;
    /** 合同保底金额 */
    private BigDecimal contractAmount;
    /** 分成方式 */
    private String shareMethod;
    /** 分成比例（%） */
    private BigDecimal shareRatio;
    /** 甲方累计收益 */
    private BigDecimal partyARevenue;
    /** 超保底金额 */
    private BigDecimal excessAmount;
    /** 乙方累计收益 */
    private BigDecimal partyBRevenue;
    /** 历史已结算 */
    private BigDecimal prevSettled;
    /** 累计版可结算金额 */
    private BigDecimal cumulativeSettlementAmount;
    /** 本期结算金额（月算版） */
    private BigDecimal monthlySettlementAmount;
    /** 本期结算金额 */
    private BigDecimal settlementAmount;
    /** 税损金额 */
    private BigDecimal taxLossAmount;
    /** 端原生免费成本 */
    private BigDecimal nativeFreeCost;
    /** 端原生付费成本 */
    private BigDecimal nativePaidCost;
    /** 小程序免费成本 */
    private BigDecimal miniAppFreeCost;
    /** 小程序付费成本 */
    private BigDecimal miniAppPaidCost;
    private BigDecimal paidAmount;
    private LocalDate paymentDate;
    private String settlementStatus;
    // 开票信息（由 fillPayerInfo 填充）
    private String invoiceType;
    private BigDecimal taxRate;
    private String invoiceContent;
    private String payerEntity;
    private String payerTaxNo;
    private String payerBank;
    private String payerAccount;
    private String payerAddress;
    private String payerPhone;
    // 收款方（由收款账户填充）
    private String payeeEntity;
    private String payeeBank;
    private String payeeAccount;
    private List<SettlementBillDetailItemVO> items;
}
