package com.xl.copyright.portal.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SettlementDataDayVO {
    private LocalDate statDate;
    private BigDecimal paidIncome;
    private BigDecimal freeIncome;
    private BigDecimal distributionIncome;
    private BigDecimal shareAmount;
    /** 该行叠加的红果月结金额（后端标记，仅该月最新一条日结行有值） */
    private BigDecimal hongguoAmount;
}
