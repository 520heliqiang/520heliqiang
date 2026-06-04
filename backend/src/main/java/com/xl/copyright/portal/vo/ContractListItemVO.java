package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 合同列表项 VO（含短剧标题 JOIN）
 */
@Data
public class ContractListItemVO {

    private Long contractId;
    private String contractNo;
    private String contractType;
    private Long dramaId;
    private String dramaTitle;
    private String authType;
    private Integer authNature;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal contractAmount;
    private String contractStatus;
    private LocalDateTime createTime;
}
