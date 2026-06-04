package com.xl.copyright.portal.controller;

import com.xl.copyright.common.result.Result;
import com.xl.copyright.common.service.EsignClient;
import com.xl.copyright.portal.dto.ContractApplyRequest;
import com.xl.copyright.portal.dto.ContractConfirmRequest;
import com.xl.copyright.portal.entity.BizContract;
import com.xl.copyright.portal.entity.BizDrama;
import com.xl.copyright.portal.entity.BizMember;
import com.xl.copyright.portal.entity.BizEsignContract;
import com.xl.copyright.portal.mapper.BizContractMapper;
import com.xl.copyright.portal.mapper.BizDramaMapper;
import com.xl.copyright.portal.mapper.BizEsignContractMapper;
import com.xl.copyright.portal.mapper.BizMemberMapper;
import com.xl.copyright.portal.vo.ContractDetailVO;
import com.xl.copyright.portal.vo.ContractListItemVO;
import com.xl.copyright.security.LoginUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.xl.copyright.common.exception.BusinessException;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Api(tags = "合同管理")
@RestController
@RequestMapping("/portal/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final BizContractMapper contractMapper;
    private final BizDramaMapper dramaMapper;
    private final BizMemberMapper memberMapper;
    private final BizEsignContractMapper esignContractMapper;
    private final EsignClient esignClient;

    @ApiOperation("合同列表")
    @GetMapping
    public Result<?> listContracts(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String contractStatus,
            @AuthenticationPrincipal LoginUser loginUser) {
        Long memberId = loginUser.getMemberId();
        String memberType = loginUser.getMemberType();
        String expectedContractType = resolveContractType(memberType);
        long offset = (page - 1) * size;
        List<ContractListItemVO> records = contractMapper.selectContractListPaged(
                memberId, memberType, keyword, contractStatus, size, offset);
        Long total = contractMapper.selectContractListCount(memberId, memberType, keyword, contractStatus);

        // KPI 统计始终基于全量（不受关键字/状态过滤影响）
        long kpiTotal   = contractMapper.selectCount(new LambdaQueryWrapper<BizContract>()
                .eq(BizContract::getMemberId, memberId)
                .eq(BizContract::getContractType, expectedContractType)
                .ne(BizContract::getContractStatus, "draft"));
        long kpiActive  = contractMapper.selectCount(new LambdaQueryWrapper<BizContract>()
                .eq(BizContract::getMemberId, memberId)
                .eq(BizContract::getContractType, expectedContractType)
                .eq(BizContract::getContractStatus, "active"));
        long kpiPending = contractMapper.selectCount(new LambdaQueryWrapper<BizContract>()
                .eq(BizContract::getMemberId, memberId)
                .eq(BizContract::getContractType, expectedContractType)
                .in(BizContract::getContractStatus, Arrays.asList(
                        "pending_confirm_a","pending_confirm_b","pending_review",
                        "pending_sign_a","pending_sign_b","pending_sign")));
        long kpiExpired = contractMapper.selectCount(new LambdaQueryWrapper<BizContract>()
                .eq(BizContract::getMemberId, memberId)
                .eq(BizContract::getContractType, expectedContractType)
                .eq(BizContract::getContractStatus, "expired"));

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("active", kpiActive);
        result.put("pendingSign", kpiPending);
        result.put("expired", kpiExpired);
        result.put("kpiTotal", kpiTotal);
        return Result.success(result);
    }

    @ApiOperation("合同详情")
    @GetMapping("/{id}")
    public Result<?> getContract(@PathVariable Long id,
                                 @AuthenticationPrincipal LoginUser loginUser) {
        // 校验归属
        BizContract contract = contractMapper.selectById(id);
        if (contract == null || !contract.getMemberId().equals(loginUser.getMemberId())) {
            return Result.error("无权查看该合同");
        }
        if (!Objects.equals(contract.getContractType(), resolveContractType(loginUser.getMemberType()))) {
            return Result.error("无权查看该合同");
        }
        ContractDetailVO detail = contractMapper.selectContractDetail(id, loginUser.getMemberType());
        if (detail == null) return Result.error("合同不存在");
        return Result.success(detail);
    }

    @ApiOperation("获取e签宝签署链接")
    @GetMapping("/{id}/sign-url")
    public Result<?> getSignUrl(@PathVariable Long id,
                                @AuthenticationPrincipal LoginUser loginUser) {
        BizContract contract = contractMapper.selectById(id);
        if (contract == null || !contract.getMemberId().equals(loginUser.getMemberId())) {
            throw new BusinessException("合同不存在或无权操作");
        }
        if (!"pending_sign".equals(contract.getContractStatus())) {
            throw new BusinessException("当前合同状态无需签署");
        }
        // esignFlowId 由管理后台写入 biz_esign_contract，不在 biz_contract 中
        BizEsignContract esignRecord = esignContractMapper.findByContractId(id);
        if (esignRecord == null || esignRecord.getEsignFlowId() == null) {
            throw new BusinessException("签署流程尚未创建，请联系平台");
        }
        BizMember member = memberMapper.selectById(loginUser.getMemberId());
        String signUrl = esignClient.getSignerUrl(esignRecord.getEsignFlowId(), member.getPhone());
        Map<String, String> data = new HashMap<>();
        data.put("signUrl", signUrl);
        return Result.success(data);
    }

    @ApiOperation("主动同步 e签宝 签署状态")
    @PostMapping("/{id}/sync-sign-status")
    public Result<?> syncSignStatus(@PathVariable Long id,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        BizContract contract = contractMapper.selectById(id);
        if (contract == null || !contract.getMemberId().equals(loginUser.getMemberId())) {
            throw new BusinessException("合同不存在或无权操作");
        }
        BizEsignContract esignRecord = esignContractMapper.findByContractId(id);
        if (esignRecord == null || esignRecord.getEsignFlowId() == null) {
            throw new BusinessException("签署流程尚未创建");
        }

        JSONObject data = esignClient.getFlowDetail(esignRecord.getEsignFlowId());
        int flowStatus = data.getInt("signFlowStatus", 0);
        log.info("[syncSignStatus] contractId={} flowStatus={} rawData={}", id, flowStatus, data);

        BizContract update = new BizContract();
        update.setContractId(id);
        update.setUpdateTime(LocalDateTime.now());

        // 解析每个签署方的完成状态
        // signerType=0 → 个人签署方（甲方/门户端会员）→ esign_status_a
        // signerType=1 → 机构签署方（乙方/平台方）→ esign_status_b
        // e签宝 v3 signStatus: 2=已完成，其余均视为未完成
        // 注意：字段名是 signers（非 signerList），状态字段是 signStatus（非 signerStatus）
        JSONArray signerList = data.getJSONArray("signers");
        if (signerList != null) {
            for (int i = 0; i < signerList.size(); i++) {
                JSONObject signer = signerList.getJSONObject(i);
                int signerType = signer.getInt("signerType", -1);
                int status = signer.getInt("signStatus", -1);
                log.info("[syncSignStatus] signer[{}] signerType={} signStatus={}", i, signerType, status);
                if (signerType == 0) {       // 个人签署方 = 甲方（门户端会员）
                    update.setEsignStatusA(status == 2 ? "SIGNED" : "PENDING");
                } else if (signerType == 1) { // 机构签署方 = 乙方（平台方）
                    update.setEsignStatusB(status == 2 ? "SIGNED" : "PENDING");
                }
            }
        }

        // 流程整体完成（signFlowStatus=2）时兜底补全双方状态，并更新合同为 active
        if (flowStatus == 2) {
            update.setEsignStatusA("SIGNED");
            update.setEsignStatusB("SIGNED");
            if (!"active".equals(contract.getContractStatus())) {
                update.setContractStatus("active");
                try {
                    String downloadUrl = esignClient.getFileDownloadUrl(esignRecord.getEsignFlowId());
                    if (downloadUrl != null) update.setContractUrl(downloadUrl);
                } catch (Exception e) {
                    log.warn("[syncSignStatus] 获取签署文件失败: {}", e.getMessage());
                }
            }
        }

        contractMapper.updateById(update);
        // 返回最新状态供前端直接使用
        Map<String, Object> result = new HashMap<>();
        result.put("flowStatus", flowStatus);
        result.put("esignStatusA", update.getEsignStatusA() != null ? update.getEsignStatusA() : contract.getEsignStatusA());
        result.put("esignStatusB", update.getEsignStatusB() != null ? update.getEsignStatusB() : contract.getEsignStatusB());
        result.put("contractStatus", update.getContractStatus() != null ? update.getContractStatus() : contract.getContractStatus());
        return Result.success(result);
    }

    @ApiOperation("甲方提交信息确认（pending_confirm_a → pending_confirm_b）")
    @PutMapping("/{id}/confirm")
    public Result<?> confirmContract(@PathVariable Long id,
                                     @RequestBody(required = false) ContractConfirmRequest req,
                                     @AuthenticationPrincipal LoginUser loginUser) {
        BizContract contract = contractMapper.selectById(id);
        if (contract == null || !contract.getMemberId().equals(loginUser.getMemberId())) {
            throw new BusinessException("合同不存在或无权操作");
        }
        if (!"pending_confirm_a".equals(contract.getContractStatus())) {
            throw new BusinessException("当前状态无法提交");
        }
        LambdaUpdateWrapper<BizContract> wrapper = new LambdaUpdateWrapper<BizContract>()
                .eq(BizContract::getContractId, id)
                .set(BizContract::getContractStatus, "pending_confirm_b")
                .set(BizContract::getUpdateTime, LocalDateTime.now());
        if (req != null) {
            if (req.getSigningSubject() != null && !req.getSigningSubject().isEmpty()) {
                wrapper.set(BizContract::getSigningSubject, req.getSigningSubject());
            }
            if (req.getInvoiceType() != null && !req.getInvoiceType().isEmpty()) {
                wrapper.set(BizContract::getInvoiceType, req.getInvoiceType());
            }
            if (req.getInvoiceTaxRate() != null) {
                wrapper.set(BizContract::getInvoiceTaxRate, req.getInvoiceTaxRate());
            }
            // remarks 允许清空，直接覆盖
            wrapper.set(BizContract::getRemarks, req.getRemarks());
        }
        contractMapper.update(null, wrapper);
        return Result.success();
    }

    @ApiOperation("签署合同（已废弃，由e签宝回调触发）")
    @PostMapping("/{id}/sign")
    @Deprecated
    public Result<?> signContract(@PathVariable Long id,
                                  @AuthenticationPrincipal LoginUser loginUser) {
        throw new BusinessException("请通过e签宝完成签署");
    }

    @ApiOperation("发起签约申请")
    @PostMapping("/apply")
    public Result<?> applyContract(@RequestBody @Valid ContractApplyRequest req,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        BizDrama drama = dramaMapper.selectById(req.getDramaId());
        if (drama == null || !drama.getMemberId().equals(loginUser.getMemberId())) {
            return Result.error("短剧不存在或无权操作");
        }
        if (!Arrays.asList(3, 6).contains(req.getInvoiceTaxRate())) {
            return Result.error("发票税点只能为 3 或 6");
        }
        if (!Arrays.asList("1", "2").contains(req.getInvoiceType())) {
            return Result.error("发票类型值无效");
        }

        LocalDateTime now = LocalDateTime.now();
        BizContract contract = new BizContract();
        contract.setContractNo("CT-" + now.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-" + String.format("%04d", (long)(Math.random() * 9999)));
        contract.setMemberId(loginUser.getMemberId());
        contract.setAuthPlatform(req.getAuthPlatform());
        contract.setRemarks(req.getRemarks());
        contract.setInvoiceType(req.getInvoiceType());
        contract.setInvoiceTaxRate(req.getInvoiceTaxRate());
        contract.setContractStatus("pending_sign_a");
        contract.setCreateTime(now);
        contract.setUpdateTime(now);
        contractMapper.insert(contract);

        // 回写 contract_id 到短剧，并更新签约状态为 pending（一对多关联关系建立）
        BizDrama update = new BizDrama();
        update.setDramaId(req.getDramaId());
        update.setContractId(contract.getContractId());
        update.setSignStatus("pending");
        dramaMapper.updateById(update);

        return Result.success(contract.getContractId());
    }

    private String resolveContractType(String memberType) {
        return "scriptwriter".equals(memberType) ? "text" : "video";
    }


}
