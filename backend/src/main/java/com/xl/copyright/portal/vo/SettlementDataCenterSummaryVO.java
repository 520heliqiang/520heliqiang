package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SettlementDataCenterSummaryVO {

    private BigDecimal yesterdayEstimate;

    private String yesterdayDate;

    private BigDecimal yesterdayTrend;

    private BigDecimal monthEstimate;

    private String monthLabel;

    private BigDecimal monthTrend;

    private BigDecimal totalEstimate;

    private BigDecimal miniProgramShareTotal;

    private BigDecimal nativeShareTotal;

    private BigDecimal pddShareTotal;

    private BigDecimal totalShareTotal;

    private BigDecimal settledAmountTotal;

    private BigDecimal taxLossAmountTotal;

    private Long totalCount;
}
