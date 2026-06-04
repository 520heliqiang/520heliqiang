package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SettlementDataCenterDetailVO {

    private String statDate;

    private BigDecimal miniProgramShare;

    private BigDecimal nativeShare;

    private BigDecimal pddShare;

    private BigDecimal totalShare;
}
