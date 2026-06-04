package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardPlatformIncomeVO {
    private BigDecimal douyinMiniAppIncome = BigDecimal.ZERO;
    private BigDecimal weixinMiniAppIncome = BigDecimal.ZERO;
    private BigDecimal nativeIncome = BigDecimal.ZERO;
    private BigDecimal contentDistributionIncome = BigDecimal.ZERO;
    private BigDecimal miniProgramShareTotal = BigDecimal.ZERO;
    private BigDecimal nativeShareTotal = BigDecimal.ZERO;
    private BigDecimal pddShareTotal = BigDecimal.ZERO;
    private BigDecimal totalShareTotal = BigDecimal.ZERO;
}
