package com.xl.copyright.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xl.copyright.portal.entity.BizContract;
import com.xl.copyright.portal.entity.BizDrama;
import com.xl.copyright.portal.entity.BizNotification;
import com.xl.copyright.portal.entity.BizScriptSubmission;
import com.xl.copyright.portal.mapper.BizContractMapper;
import com.xl.copyright.portal.mapper.BizDramaMapper;
import com.xl.copyright.portal.mapper.BizNotificationMapper;
import com.xl.copyright.portal.mapper.BizScriptSubmissionMapper;
import com.xl.copyright.portal.service.DashboardService;
import com.xl.copyright.portal.service.IncomeQueryService;
import com.xl.copyright.portal.vo.DashboardPlatformIncomeVO;
import com.xl.copyright.portal.vo.DashboardVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final String MEMBER_TYPE_SCRIPTWRITER = "scriptwriter";

    private final BizDramaMapper dramaMapper;
    private final BizScriptSubmissionMapper scriptSubmissionMapper;
    private final BizContractMapper contractMapper;
    private final BizNotificationMapper notificationMapper;
    private final IncomeQueryService incomeQueryService;

    public DashboardServiceImpl(BizDramaMapper dramaMapper,
                                BizScriptSubmissionMapper scriptSubmissionMapper,
                                BizContractMapper contractMapper,
                                BizNotificationMapper notificationMapper,
                                IncomeQueryService incomeQueryService) {
        this.dramaMapper = dramaMapper;
        this.scriptSubmissionMapper = scriptSubmissionMapper;
        this.contractMapper = contractMapper;
        this.notificationMapper = notificationMapper;
        this.incomeQueryService = incomeQueryService;
    }

    @Override
    public DashboardVO getOverview(Long memberId, String memberType) {
        DashboardVO vo = new DashboardVO();
        boolean scriptwriter = MEMBER_TYPE_SCRIPTWRITER.equals(memberType);

        // ── 作品统计 ──
        if (scriptwriter) {
            fillScriptWorkStats(vo, memberId);
        } else {
            fillDramaWorkStats(vo, memberId);
        }

        // 已签约：合同已生效
        vo.setDramaSigned(contractMapper.selectCount(
                new LambdaQueryWrapper<BizContract>()
                        .eq(BizContract::getMemberId, memberId)
                        .eq(BizContract::getContractStatus, "active")));

        // 待签约：合同流程进行中（非草稿、非生效、非到期、非拒绝）
        vo.setDramaPending(contractMapper.selectCount(
                new LambdaQueryWrapper<BizContract>()
                        .eq(BizContract::getMemberId, memberId)
                        .in(BizContract::getContractStatus, Arrays.asList(
                                "pending_confirm_a", "pending_confirm_b",
                                "pending_review", "pending_sign_a",
                                "pending_sign_b", "pending_sign"))));

        // ── 合同统计 ──
        vo.setContractTotal(contractMapper.selectCount(
                new LambdaQueryWrapper<BizContract>()
                        .eq(BizContract::getMemberId, memberId)
                        .ne(BizContract::getContractStatus, "draft")));

        vo.setContractActive(contractMapper.selectCount(
                new LambdaQueryWrapper<BizContract>()
                        .eq(BizContract::getMemberId, memberId)
                        .eq(BizContract::getContractStatus, "active")));

        // ── 收益统计 ──
        vo.setSettlementTotal(BigDecimal.ZERO);
        DashboardPlatformIncomeVO platformIncome = new DashboardPlatformIncomeVO();
        try {
            platformIncome = incomeQueryService.getDashboardSettlementDataCenterIncome(memberId, memberType);
        } catch (Exception ignored) {
        }
        vo.setPlatformIncome(platformIncome);

        // ── 未读消息 ──
        vo.setUnreadCount(notificationMapper.selectCount(
                new LambdaQueryWrapper<BizNotification>()
                        .eq(BizNotification::getMemberId, memberId)
                        .eq(BizNotification::getIsRead, "0")));

        // ── 最近作品（5条） ──
        vo.setRecentDramas(scriptwriter ? listRecentScripts(memberId) : listRecentDramas(memberId));

        // ── 最近通知（5条） ──
        List<BizNotification> notifs = notificationMapper.selectList(
                new LambdaQueryWrapper<BizNotification>()
                        .eq(BizNotification::getMemberId, memberId)
                        .orderByDesc(BizNotification::getCreateTime)
                        .last("LIMIT 5"));
        vo.setRecentNotifications(notifs.stream()
                .map(n -> DashboardVO.NotificationItemVO.builder()
                        .notifyId(n.getNotifyId())
                        .notifyType(n.getNotifyType())
                        .title(n.getTitle())
                        .content(n.getContent())
                        .isRead(n.getIsRead())
                        .createTime(n.getCreateTime())
                        .build())
                .collect(Collectors.toList()));

        // ── 最近合同（5条） ──
        List<BizContract> contracts = contractMapper.selectList(
                new LambdaQueryWrapper<BizContract>()
                        .eq(BizContract::getMemberId, memberId)
                        .orderByDesc(BizContract::getCreateTime)
                        .last("LIMIT 5"));
        List<Long> contractIds = contracts.stream()
                .map(BizContract::getContractId).filter(id -> id != null).distinct()
                .collect(Collectors.toList());
        Map<Long, String> dramaAuthTypeMap = contractIds.isEmpty() ? Collections.emptyMap() :
                dramaMapper.selectList(new LambdaQueryWrapper<BizDrama>()
                                .in(BizDrama::getContractId, contractIds)
                                .eq(BizDrama::getDelFlag, "0"))
                        .stream()
                        .collect(Collectors.toMap(
                                BizDrama::getContractId,
                                d -> d.getAuthType() != null ? d.getAuthType() : "",
                                (left, right) -> left));
        vo.setRecentContracts(contracts.stream()
                .map(c -> DashboardVO.ContractItemVO.builder()
                        .contractId(c.getContractId())
                        .contractNo(c.getContractNo())
                        .authType(dramaAuthTypeMap.getOrDefault(c.getContractId(), ""))
                        .contractAmount(c.getContractAmount())
                        .contractStatus(c.getContractStatus())
                        .createTime(c.getCreateTime())
                        .build())
                .collect(Collectors.toList()));

        return vo;
    }

    private void fillDramaWorkStats(DashboardVO vo, Long memberId) {
        vo.setDramaTotal(dramaMapper.selectCount(
                new LambdaQueryWrapper<BizDrama>().eq(BizDrama::getMemberId, memberId)));

        vo.setDramaAuditing(dramaMapper.selectCount(
                new LambdaQueryWrapper<BizDrama>()
                        .eq(BizDrama::getMemberId, memberId)
                        .in(BizDrama::getAuditStatus, Arrays.asList("pending", "reviewing"))));

        vo.setDramaApproved(dramaMapper.selectCount(
                new LambdaQueryWrapper<BizDrama>()
                        .eq(BizDrama::getMemberId, memberId)
                        .eq(BizDrama::getAuditStatus, "approved")));

        vo.setDramaRejected(dramaMapper.selectCount(
                new LambdaQueryWrapper<BizDrama>()
                        .eq(BizDrama::getMemberId, memberId)
                        .eq(BizDrama::getAuditStatus, "rejected")));
    }

    private void fillScriptWorkStats(DashboardVO vo, Long memberId) {
        vo.setDramaTotal(scriptSubmissionMapper.selectCount(
                new LambdaQueryWrapper<BizScriptSubmission>().eq(BizScriptSubmission::getMemberId, memberId)));

        vo.setDramaAuditing(scriptSubmissionMapper.selectCount(
                new LambdaQueryWrapper<BizScriptSubmission>()
                        .eq(BizScriptSubmission::getMemberId, memberId)
                        .in(BizScriptSubmission::getSubmitStatus, Arrays.asList(1, 2))));

        vo.setDramaApproved(scriptSubmissionMapper.selectCount(
                new LambdaQueryWrapper<BizScriptSubmission>()
                        .eq(BizScriptSubmission::getMemberId, memberId)
                        .eq(BizScriptSubmission::getSubmitStatus, 3)));

        vo.setDramaRejected(scriptSubmissionMapper.selectCount(
                new LambdaQueryWrapper<BizScriptSubmission>()
                        .eq(BizScriptSubmission::getMemberId, memberId)
                        .eq(BizScriptSubmission::getSubmitStatus, 4)));
    }

    private List<DashboardVO.DramaItemVO> listRecentDramas(Long memberId) {
        List<BizDrama> dramas = dramaMapper.selectList(
                new LambdaQueryWrapper<BizDrama>()
                        .eq(BizDrama::getMemberId, memberId)
                        .orderByDesc(BizDrama::getCreateTime)
                        .last("LIMIT 5"));
        return dramas.stream()
                .map(d -> DashboardVO.DramaItemVO.builder()
                        .dramaId(d.getDramaId())
                        .title(d.getTitle())
                        .category(d.getCategory())
                        .totalEpisodes(d.getTotalEpisodes())
                        .auditStatus(d.getAuditStatus())
                        .signStatus(d.getSignStatus())
                        .coverUrlH(d.getCoverUrlH())
                        .createTime(d.getCreateTime())
                        .build())
                .collect(Collectors.toList());
    }

    private List<DashboardVO.DramaItemVO> listRecentScripts(Long memberId) {
        List<BizScriptSubmission> scripts = scriptSubmissionMapper.selectList(
                new LambdaQueryWrapper<BizScriptSubmission>()
                        .eq(BizScriptSubmission::getMemberId, memberId)
                        .orderByDesc(BizScriptSubmission::getCreateTime)
                        .last("LIMIT 5"));
        return scripts.stream()
                .map(s -> DashboardVO.DramaItemVO.builder()
                        .dramaId(s.getScriptId())
                        .title(s.getScriptName())
                        .category("剧本")
                        .totalEpisodes(s.getTotalEpisodes())
                        .auditStatus(scriptAuditStatus(s.getSubmitStatus()))
                        .signStatus(s.getSignStatus() == null || s.getSignStatus().isEmpty() ? "unsigned" : s.getSignStatus())
                        .coverUrlH(null)
                        .createTime(s.getCreateTime())
                        .build())
                .collect(Collectors.toList());
    }

    private String scriptAuditStatus(Integer submitStatus) {
        if (submitStatus != null && submitStatus == 0) {
            return "draft";
        }
        if (submitStatus != null && submitStatus == 3) {
            return "approved";
        }
        if (submitStatus != null && submitStatus == 4) {
            return "rejected";
        }
        return "reviewing";
    }
}
