package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SettlementDataCenterItemVO {

    private Long dramaId;

    private Long contractId;

    private String projectId;

    private String workName;

    private String workType;

    private String launchDate;

    private String memberName;

    private String contractNo;

    private BigDecimal totalGuaranteeAmount;

    private BigDecimal miniProgramShare;

    private BigDecimal nativeShare;

    private BigDecimal hongguoShare;

    private BigDecimal pddShare;

    private BigDecimal totalShare;

    private BigDecimal settledAmount;

    private BigDecimal taxLossAmount;
}
