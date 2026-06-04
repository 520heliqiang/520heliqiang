package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SettlementBillDetailItemVO {
    private Long detailId;
    private Long dramaId;
    private String dramaTitle;
    private String contractNo;
    private String platformName;
    private BigDecimal rechargeAmount;
    private BigDecimal settlementAmount;
    private BigDecimal shareRatio;
}
