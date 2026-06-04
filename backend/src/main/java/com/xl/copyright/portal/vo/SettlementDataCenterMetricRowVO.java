package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SettlementDataCenterMetricRowVO {

    private String statDate;

    private String projectId;

    private Long contractId;

    private BigDecimal dailyRevenue;

    private BigDecimal cumulativeRevenue;
}
