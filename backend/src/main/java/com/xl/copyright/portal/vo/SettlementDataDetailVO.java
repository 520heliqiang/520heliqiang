package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SettlementDataDetailVO {
    private String dramaId;
    private String dramaTitle;
    private BigDecimal paidIncome;
    private BigDecimal freeIncome;
    private BigDecimal distributionIncome;
    private BigDecimal shareAmount;
}
