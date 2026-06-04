package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SettlementTemplateMetricVO {

    private BigDecimal nativeFreeRevenue;

    private BigDecimal nativePaidRevenue;

    private BigDecimal nativeNaturalRevenue;

    private BigDecimal miniAppFreeRevenue;

    private BigDecimal miniAppPaidRevenue;

    private BigDecimal hongguoRevenue;

    private BigDecimal pddRevenue;

    private BigDecimal nativeFreeCost;

    private BigDecimal nativePaidCost;

    private BigDecimal miniAppFreeCost;

    private BigDecimal miniAppPaidCost;
}
