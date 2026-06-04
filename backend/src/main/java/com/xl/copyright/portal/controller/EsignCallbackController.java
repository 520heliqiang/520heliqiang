package com.xl.copyright.portal.controller;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.xl.copyright.common.result.Result;
import com.xl.copyright.common.service.EsignClient;
import com.xl.copyright.portal.entity.BizContract;
import com.xl.copyright.portal.entity.BizEsignContract;
import com.xl.copyright.portal.entity.BizMember;
import com.xl.copyright.portal.mapper.BizContractMapper;
import com.xl.copyright.portal.mapper.BizEsignContractMapper;
import com.xl.copyright.portal.mapper.BizMemberMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.time.LocalDateTime;

/**
 * e签宝回调处理
 * 接口地址无需鉴权（已在 SecurityConfig 白名单中）
 */
@Slf4j
@Api(tags = "e签宝回调")
@RestController
@RequestMapping("/callback/esign")
@RequiredArgsConstructor
public class EsignCallbackController {

    private final BizContractMapper contractMapper;
    private final BizEsignContractMapper esignContractMapper;
    private final BizMemberMapper memberMapper;
    private final EsignClient esignClient;

    /**
     * e签宝签署回调（v3 API）
     * action 类型：
     *   SIGN_FLOW_COMPLETE  - 签署流程结束（signResult=2完成 3撤销 7拒签）
     *   SIGN_MISSON_COMPLETE - 某一签署方完成
     *   SIGN_FLOW_CANCEL    - 流程撤销
     *   SIGN_FLOW_REJECT    - 流程拒签
     */
    @ApiOperation("e签宝签署回调")
    @PostMapping
    public Result<?> callback(HttpServletRequest request) {
        try {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            String body = sb.toString();
            log.info("[Esign callback] body={}", body);

            JSONObject payload = JSONUtil.parseObj(body);
            String action     = payload.getStr("action");
            String signFlowId = payload.getStr("signFlowId");
            int signResult    = payload.getInt("signResult", 0);

            if (signFlowId == null) return Result.success();

            if ("SIGN_FLOW_COMPLETE".equalsIgnoreCase(action)) {
                if (signResult == 2) {
                    handleFlowComplete(signFlowId);
                } else {
                    log.info("[Esign callback] 流程非正常完成 signFlowId={} signResult={}", signFlowId, signResult);
                }
            } else if ("SIGN_MISSON_COMPLETE".equalsIgnoreCase(action)) {
                // 用 operator.psnAccount.accountMobile 与会员手机号比对来区分甲乙方
                JSONObject operator = payload.getJSONObject("operator");
                String operatorPhone = null;
                if (operator != null) {
                    JSONObject psnAccount = operator.getJSONObject("psnAccount");
                    if (psnAccount != null) operatorPhone = psnAccount.getStr("accountMobile");
                }
                handleSignerComplete(signFlowId, operatorPhone);
            }
        } catch (Exception e) {
            log.error("[Esign callback] 处理异常", e);
        }
        return Result.success();
    }

    private void handleSignerComplete(String signFlowId, String operatorPhone) {
        BizEsignContract esignRecord = esignContractMapper.findByFlowId(signFlowId);
        if (esignRecord == null) return;
        BizContract contract = contractMapper.selectById(esignRecord.getBizContractId());
        if (contract == null) return;

        // 用操作人手机号与会员手机号比对：匹配→甲方（门户端会员）→ esign_status_a；否则→乙方（平台方）→ esign_status_b
        BizMember member = memberMapper.selectById(contract.getMemberId());
        boolean isMember = member != null && member.getPhone() != null && member.getPhone().equals(operatorPhone);
        String field = isMember ? "esign_status_a" : "esign_status_b";

        contractMapper.update(null, new UpdateWrapper<BizContract>()
                .eq("contract_id", esignRecord.getBizContractId())
                .set(field, "SIGNED"));
        log.info("[Esign callback] 签署方完成 signFlowId={} operatorPhone={} isMember={} → {}=SIGNED",
                signFlowId, operatorPhone, isMember, field);
    }

    private void handleFlowComplete(String signFlowId) {
        // 通过 biz_esign_contract 查找关联合同
        BizEsignContract esignRecord = esignContractMapper.findByFlowId(signFlowId);
        if (esignRecord == null) {
            log.warn("[Esign callback] 未找到 signFlowId={} 对应 esign 记录", signFlowId);
            return;
        }

        BizContract contract = contractMapper.selectById(esignRecord.getBizContractId());
        if (contract == null) {
            log.warn("[Esign callback] esign 记录对应合同不存在 contractId={}", esignRecord.getBizContractId());
            return;
        }
        if ("active".equals(contract.getContractStatus())) {
            log.info("[Esign callback] 合同 {} 已是 active，跳过", contract.getContractId());
            return;
        }

        BizContract update = new BizContract();
        update.setContractId(contract.getContractId());
        update.setContractStatus("active");
        update.setEsignStatusA("SIGNED");
        update.setEsignStatusB("SIGNED");

        try {
            String downloadUrl = esignClient.getFileDownloadUrl(signFlowId);
            if (downloadUrl != null) {
                update.setContractUrl(downloadUrl);
            }
        } catch (Exception e) {
            log.warn("[Esign callback] 获取签署文件失败: {}", e.getMessage());
        }

        contractMapper.updateById(update);
        log.info("[Esign callback] 合同 {} 已更新为 active", contract.getContractId());
    }
}
