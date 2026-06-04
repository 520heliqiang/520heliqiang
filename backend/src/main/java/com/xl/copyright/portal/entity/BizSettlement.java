package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 月度结算表
 */
@Data
@TableName("biz_settlement_monthly")
public class BizSettlement implements Serializable {

    @TableId(value = "settlement_id", type = IdType.AUTO)
    private Long settlementId;

    private String settlementNo;
    private Long memberId;
    private Long dramaId;
    private Long contractId;

    /** 结算周期，格式 yyyy-MM */
    private String settlementPeriod;

    /** 总流水 */
    @TableField("total_income")
    private BigDecimal totalRevenue;
    /** 付费流水 */
    @TableField("mini_app_paid_revenue")
    private BigDecimal paidRevenue;
    /** 免费流水 */
    @TableField("mini_app_free_revenue")
    private BigDecimal freeRevenue;
    /** 累计流水 */
    @TableField("cumulative_cooperation")
    private BigDecimal cumulativeRevenue;

    /** 合同保底金额 */
    private BigDecimal contractAmount;
    /** 分成方式 */
    private String shareMethod;
    /** 分成比例（%） */
    private BigDecimal shareRatio;
    /** 超保底金额 */
    @TableField("party_b_revenue")
    private BigDecimal excessAmount;
    /** 历史已结算 */
    private BigDecimal prevSettled;

    /** 本期结算金额（应结） */
    private BigDecimal settlementAmount;

    /** 结算状态：pending/processing/withdrawn */
    private String settlementStatus;

    /** 已付金额 */
    private BigDecimal paidAmount;

    /** 到账日期 */
    private LocalDate paymentDate;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
