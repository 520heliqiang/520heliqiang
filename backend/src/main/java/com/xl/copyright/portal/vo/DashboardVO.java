package com.xl.copyright.portal.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 工作台概览 VO
 */
@Data
public class DashboardVO {

    /* ── 作品统计 ── */
    /** 投稿总数 */
    private long dramaTotal;
    /** 审核中（pending + reviewing） */
    private long dramaAuditing;
    /** 审核通过 */
    private long dramaApproved;
    /** 未通过审核 */
    private long dramaRejected;
    /** 已签约 */
    private long dramaSigned;
    /** 待签约（signStatus=pending） */
    private long dramaPending;

    /* ── 合同统计 ── */
    /** 合同总数 */
    private long contractTotal;
    /** 生效合同数 */
    private long contractActive;

    /* ── 收益统计 ── */
    /** 累计结算金额（实付） */
    private BigDecimal settlementTotal = BigDecimal.ZERO;
    /** 上月平台收益汇总 */
    private DashboardPlatformIncomeVO platformIncome;

    /* ── 消息 ── */
    /** 未读消息数 */
    private long unreadCount;

    /* ── 列表 ── */
    private List<DramaItemVO> recentDramas;
    private List<NotificationItemVO> recentNotifications;
    private List<ContractItemVO> recentContracts;

    // ─────────────────────────────────────────────────────────────
    // Inner VO classes
    // ─────────────────────────────────────────────────────────────

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DramaItemVO {
        private Long dramaId;
        private String title;
        private String category;
        private Integer totalEpisodes;
        /** draft/pending/reviewing/approved/rejected */
        private String auditStatus;
        /** unsigned/pending/signed */
        private String signStatus;
        /** 竖版封面图完整 URL */
        private String coverUrlH;
        private LocalDateTime createTime;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NotificationItemVO {
        private Long notifyId;
        /** audit_result/contract/settlement/system */
        private String notifyType;
        private String title;
        private String content;
        /** 0-未读 1-已读 */
        private String isRead;
        private LocalDateTime createTime;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ContractItemVO {
        private Long contractId;
        private String contractNo;
        /** exclusive/non_exclusive/buyout/joint */
        private String authType;
        private BigDecimal contractAmount;
        /** draft/pending_review/.../active/expired/rejected */
        private String contractStatus;
        private LocalDateTime createTime;
    }
}
