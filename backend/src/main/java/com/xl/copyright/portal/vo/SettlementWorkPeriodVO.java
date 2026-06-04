package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SettlementWorkPeriodVO {

    private Long settlementId;

    private String settlementPeriod;

    private BigDecimal settlementAmount;

    private BigDecimal taxLossAmount;

    private BigDecimal paidAmount;

    private String settlementStatus;

    private LocalDate paymentDate;
}
