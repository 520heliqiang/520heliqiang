package com.xl.copyright.portal.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class SettlementListItemVO {
    private Long settlementId;
    private String settlementNo;
    private Long dramaId;
    private Long contractId;
    private String dramaTitle;
    private String category;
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
    /** 本期结算金额 */
    private BigDecimal settlementAmount;
    private BigDecimal paidAmount;
    private LocalDate paymentDate;
    /** pending/processing/withdrawn */
    private String settlementStatus;
    private LocalDateTime createTime;
}
