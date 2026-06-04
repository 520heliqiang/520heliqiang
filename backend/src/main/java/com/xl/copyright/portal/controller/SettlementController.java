package com.xl.copyright.portal.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.xl.copyright.common.result.Result;
import com.xl.copyright.portal.entity.BizMemberPayment;
import com.xl.copyright.portal.entity.BizSettlement;
import com.xl.copyright.portal.entity.BizSettlementAttachment;
import com.xl.copyright.portal.dto.SettlementAttachmentSaveRequest;
import com.xl.copyright.portal.mapper.BizSettlementAttachmentMapper;
import com.xl.copyright.portal.mapper.BizMemberPaymentMapper;
import com.xl.copyright.portal.mapper.BizSettlementChannelMapper;
import com.xl.copyright.portal.mapper.BizSettlementMapper;
import com.xl.copyright.portal.service.IncomeQueryService;
import com.xl.copyright.portal.service.SettlementExcelExportService;
import com.xl.copyright.portal.service.SettlementPdfService;
import com.xl.copyright.portal.vo.SettlementAttachmentGroupVO;
import com.xl.copyright.portal.vo.SettlementAttachmentVO;
import com.xl.copyright.portal.vo.SettlementBillDetailVO;
import com.xl.copyright.portal.vo.SettlementDataCenterDetailVO;
import com.xl.copyright.portal.vo.SettlementDataCenterDetailPageVO;
import com.xl.copyright.portal.vo.SettlementDataCenterPageVO;
import com.xl.copyright.portal.vo.SettlementDataCenterSummaryVO;
import com.xl.copyright.portal.vo.SettlementDataDetailVO;
import com.xl.copyright.portal.vo.SettlementListItemVO;
import com.xl.copyright.portal.vo.SettlementWorkPeriodVO;
import com.xl.copyright.security.LoginUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "我的结算")
@RestController
@RequestMapping("/portal/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private static final String PAYER_INVOICE_TYPE = "增值税专用发票";
    private static final BigDecimal PAYER_TAX_RATE = new BigDecimal("6.00");
    private static final String PAYER_INVOICE_CONTENT = "按合同类目";
    private static final String PAYER_ENTITY = "天津星链视界信息技术有限公司";
    private static final String PAYER_TAX_NO = "91120222MAD76W2935";
    private static final String PAYER_BANK = "招商银行望京支行";
    private static final String PAYER_ACCOUNT = "110960489410001";
    private static final String PAYER_ADDRESS = "天津市武清区下朱庄街道天湖路 172号355室";
    private static final String PAYER_PHONE = "010-65009170";

    private final BizSettlementMapper settlementMapper;
    private final BizSettlementAttachmentMapper settlementAttachmentMapper;
    private final BizSettlementChannelMapper settlementChannelMapper;
    private final BizMemberPaymentMapper paymentMapper;
    private final SettlementPdfService settlementPdfService;
    private final SettlementExcelExportService settlementExcelExportService;
    private final IncomeQueryService incomeQueryService;

    @ApiOperation("结算列表")
    @GetMapping
    public Result<?> listSettlements(@AuthenticationPrincipal LoginUser loginUser) {
        Long memberId = loginUser.getMemberId();

        List<SettlementListItemVO> records = settlementMapper.selectSettlementList(memberId);

        BigDecimal totalAmount = records.stream()
                .map(r -> r.getSettlementAmount() != null ? r.getSettlementAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paidAmount = records.stream()
                .map(r -> r.getPaidAmount() != null ? r.getPaidAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pendingAmount = records.stream()
                .filter(r -> "pending".equals(r.getSettlementStatus()))
                .map(this::calcOutstandingAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal processingAmount = records.stream()
                .filter(r -> "processing".equals(r.getSettlementStatus()))
                .map(this::calcOutstandingAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long processingCount = records.stream()
                .filter(r -> "processing".equals(r.getSettlementStatus()))
                .count();

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", records.size());
        result.put("totalAmount", totalAmount);
        result.put("paidAmount", paidAmount);
        result.put("pendingAmount", pendingAmount);
        result.put("processingAmount", processingAmount);
        result.put("processingCount", processingCount);
        return Result.success(result);
    }

    @ApiOperation("作品结算账期列表")
    @GetMapping("/work-periods")
    public Result<?> settlementWorkPeriods(@AuthenticationPrincipal LoginUser loginUser,
                                           @RequestParam String projectId,
                                           @RequestParam Long contractId) {
        Long memberId = loginUser.getMemberId();
        String contractType = resolveContractType(loginUser.getMemberType());
        List<SettlementWorkPeriodVO> records = settlementMapper.selectSettlementWorkPeriods(
                memberId, projectId, contractId, contractType);
        return Result.success(records);
    }

    @ApiOperation("结算中心作品列表")
    @GetMapping("/center-list")
    public Result<?> settlementCenterList(@AuthenticationPrincipal LoginUser loginUser,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) String year,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int pageSize) {
        int safePage = Math.max(1, page);
        int safePageSize = Math.min(Math.max(1, pageSize), 200);
        int offset = (safePage - 1) * safePageSize;
        boolean scriptwriter = "scriptwriter".equals(loginUser.getMemberType());
        List<com.xl.copyright.portal.vo.SettlementDataCenterItemVO> records =
                scriptwriter
                        ? settlementChannelMapper.selectScriptwriterSettlementCenterList(loginUser.getMemberId(), keyword, year, safePageSize, offset)
                        : settlementChannelMapper.selectProducerSettlementCenterList(loginUser.getMemberId(), keyword, year, safePageSize, offset);
        Long total = scriptwriter
                ? settlementChannelMapper.selectScriptwriterSettlementCenterCount(loginUser.getMemberId(), keyword, year)
                : settlementChannelMapper.selectProducerSettlementCenterCount(loginUser.getMemberId(), keyword, year);
        SettlementDataCenterSummaryVO summary = scriptwriter
                ? settlementChannelMapper.selectScriptwriterSettlementCenterSummary(loginUser.getMemberId(), keyword, year)
                : settlementChannelMapper.selectProducerSettlementCenterSummary(loginUser.getMemberId(), keyword, year);

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total == null ? 0 : total);
        result.put("page", safePage);
        result.put("pageSize", safePageSize);
        result.put("summary", summary);
        return Result.success(result);
    }

    @ApiOperation("结算数据列表")
    @GetMapping("/data-center")
    public Result<?> settlementData(@AuthenticationPrincipal LoginUser loginUser,
                                    @RequestParam(required = false)
                                    @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateFrom,
                                    @RequestParam(required = false)
                                    @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateTo,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int pageSize) {
        Long memberId = loginUser.getMemberId();
        Map<String, Object> result = incomeQueryService.getSettlementDataPage(
                memberId,
                toStatDate(dateFrom),
                toStatDate(dateTo),
                Math.max(1, page),
                Math.min(Math.max(1, pageSize), 200)
        );
        return Result.success(result);
    }

    @ApiOperation("结算附件列表")
    @GetMapping("/{settlementId}/attachments")
    public Result<?> settlementAttachments(@AuthenticationPrincipal LoginUser loginUser,
                                           @PathVariable Long settlementId) {
        if (!hasOwnedSettlement(loginUser.getMemberId(), settlementId)) {
            return Result.error("结算单不存在");
        }
        SettlementAttachmentGroupVO result = new SettlementAttachmentGroupVO();
        List<BizSettlementAttachment> attachments = settlementAttachmentMapper.selectList(
                new LambdaQueryWrapper<BizSettlementAttachment>()
                        .eq(BizSettlementAttachment::getSettlementId, settlementId)
                        .eq(BizSettlementAttachment::getDelFlag, "0")
                        .orderByDesc(BizSettlementAttachment::getCreateTime)
                        .orderByDesc(BizSettlementAttachment::getAttachmentId)
        );
        for (BizSettlementAttachment attachment : attachments) {
            SettlementAttachmentVO item = toAttachmentVO(attachment);
            if ("receipt".equals(attachment.getAttachmentType())) {
                result.getReceiptFiles().add(item);
            } else {
                result.getDocumentFiles().add(item);
            }
        }
        return Result.success(result);
    }

    @ApiOperation("保存结算附件")
    @PostMapping("/{settlementId}/attachments")
    public Result<?> saveSettlementAttachments(@AuthenticationPrincipal LoginUser loginUser,
                                               @PathVariable Long settlementId,
                                               @RequestBody SettlementAttachmentSaveRequest request) {
        if (!hasOwnedSettlement(loginUser.getMemberId(), settlementId)) {
            return Result.error("结算单不存在");
        }

        settlementAttachmentMapper.update(null,
                new LambdaUpdateWrapper<BizSettlementAttachment>()
                        .eq(BizSettlementAttachment::getSettlementId, settlementId)
                        .eq(BizSettlementAttachment::getDelFlag, "0")
                        .set(BizSettlementAttachment::getDelFlag, "1")
                        .set(BizSettlementAttachment::getUpdateBy, String.valueOf(loginUser.getMemberId())));

        saveAttachments(settlementId, "receipt", request == null ? null : request.getReceiptFiles(), loginUser);
        saveAttachments(settlementId, "document", request == null ? null : request.getDocumentFiles(), loginUser);
        return Result.success();
    }

    @ApiOperation("结算数据按日明细")
    @GetMapping("/data-center/detail")
    public Result<?> settlementDataDetail(@AuthenticationPrincipal LoginUser loginUser,
                                          @RequestParam
                                          @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate statDate,
                                          @RequestParam(required = false, defaultValue = "false") boolean includeHongguo) {
        Long memberId = loginUser.getMemberId();
        List<SettlementDataDetailVO> records = incomeQueryService.getSettlementDataDetailRows(
                memberId,
                toStatDate(statDate),
                includeHongguo
        );
        return Result.success(records);
    }

    @ApiOperation("制作方结算数据中心列表")
    @GetMapping("/data-center/producer")
    public Result<?> producerSettlementDataCenter(@AuthenticationPrincipal LoginUser loginUser,
                                                  @RequestParam(required = false)
                                                  @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateFrom,
                                                  @RequestParam(required = false)
                                                  @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateTo,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int pageSize) {
        Result<?> authResult = validateMemberType(loginUser, "producer");
        if (authResult != null) {
            return authResult;
        }
        SettlementDataCenterPageVO result = incomeQueryService.getProducerSettlementDataCenterPage(
                loginUser.getMemberId(),
                keyword,
                toStatDate(dateFrom),
                toStatDate(dateTo),
                Math.max(1, page),
                Math.min(Math.max(1, pageSize), 200)
        );
        return Result.success(result);
    }

    @ApiOperation("制作方结算数据中心详情")
    @GetMapping("/data-center/producer/detail")
    public Result<?> producerSettlementDataCenterDetail(@AuthenticationPrincipal LoginUser loginUser,
                                                        @RequestParam String projectId,
                                                        @RequestParam(required = false) Long contractId,
                                                        @RequestParam(required = false)
                                                        @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateFrom,
                                                        @RequestParam(required = false)
                                                        @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateTo,
                                                        @RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(defaultValue = "20") int pageSize) {
        Result<?> authResult = validateMemberType(loginUser, "producer");
        if (authResult != null) {
            return authResult;
        }
        SettlementDataCenterDetailPageVO result = incomeQueryService.getProducerSettlementDataCenterDetail(
                loginUser.getMemberId(), projectId, contractId, toStatDate(dateFrom), toStatDate(dateTo),
                Math.max(1, page), Math.min(Math.max(1, pageSize), 200));
        return Result.success(result);
    }

    @ApiOperation("剧本方结算数据中心列表")
    @GetMapping("/data-center/scriptwriter")
    public Result<?> scriptwriterSettlementDataCenter(@AuthenticationPrincipal LoginUser loginUser,
                                                      @RequestParam(required = false)
                                                      @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateFrom,
                                                      @RequestParam(required = false)
                                                      @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateTo,
                                                      @RequestParam(required = false) String keyword,
                                                      @RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "10") int pageSize) {
        Result<?> authResult = validateMemberType(loginUser, "scriptwriter");
        if (authResult != null) {
            return authResult;
        }
        SettlementDataCenterPageVO result = incomeQueryService.getScriptwriterSettlementDataCenterPage(
                loginUser.getMemberId(),
                keyword,
                toStatDate(dateFrom),
                toStatDate(dateTo),
                Math.max(1, page),
                Math.min(Math.max(1, pageSize), 200)
        );
        return Result.success(result);
    }

    @ApiOperation("剧本方结算数据中心详情")
    @GetMapping("/data-center/scriptwriter/detail")
    public Result<?> scriptwriterSettlementDataCenterDetail(@AuthenticationPrincipal LoginUser loginUser,
                                                            @RequestParam String projectId,
                                                            @RequestParam(required = false) Long contractId,
                                                            @RequestParam(required = false)
                                                            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateFrom,
                                                            @RequestParam(required = false)
                                                            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateTo,
                                                            @RequestParam(defaultValue = "1") int page,
                                                            @RequestParam(defaultValue = "20") int pageSize) {
        Result<?> authResult = validateMemberType(loginUser, "scriptwriter");
        if (authResult != null) {
            return authResult;
        }
        SettlementDataCenterDetailPageVO result = incomeQueryService.getScriptwriterSettlementDataCenterDetail(
                loginUser.getMemberId(), projectId, contractId, toStatDate(dateFrom), toStatDate(dateTo),
                Math.max(1, page), Math.min(Math.max(1, pageSize), 200));
        return Result.success(result);
    }

    @ApiOperation("结算单详情")
    @GetMapping("/{settlementId}/detail")
    public Result<?> settlementBillDetail(@AuthenticationPrincipal LoginUser loginUser,
                                          @PathVariable Long settlementId) {
        Long memberId = loginUser.getMemberId();
        SettlementBillDetailVO detail = loadSettlementBillDetail(memberId, settlementId);
        if (detail == null) {
            return Result.error("结算单不存在");
        }
        return Result.success(detail);
    }

    @ApiOperation("下载结算单 PDF")
    @GetMapping(value = "/{settlementId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadSettlementBill(@AuthenticationPrincipal LoginUser loginUser,
                                                         @PathVariable Long settlementId) {
        Long memberId = loginUser.getMemberId();
        SettlementBillDetailVO detail = loadSettlementBillDetail(memberId, settlementId);
        if (detail == null) {
            return ResponseEntity.notFound().build();
        }
        byte[] content = settlementPdfService.generate(detail);
        String fileName = "结算单-" + (detail.getSettlementNo() != null ? detail.getSettlementNo() : settlementId) + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(fileName, StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .body(content);
    }

    @ApiOperation("下载结算单 Excel")
    @GetMapping(value = "/{settlementId}/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> downloadSettlementBillExcel(@AuthenticationPrincipal LoginUser loginUser,
                                                              @PathVariable Long settlementId) {
        Long memberId = loginUser.getMemberId();
        SettlementBillDetailVO detail = loadSettlementBillDetail(memberId, settlementId);
        if (detail == null) {
            return ResponseEntity.notFound().build();
        }
        byte[] content = settlementExcelExportService.generate(detail);
        String fileName = "结算单-" + (detail.getSettlementNo() != null ? detail.getSettlementNo() : settlementId) + ".xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(fileName, StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .body(content);
    }

    @ApiOperation("结算确认")
    @PutMapping("/{settlementId}/confirm")
    public Result<?> confirmSettlement(@AuthenticationPrincipal LoginUser loginUser,
                                       @PathVariable Long settlementId) {
        Long memberId = loginUser.getMemberId();
        String settlementStatus = settlementMapper.selectSettlementStatus(memberId, settlementId);
        if (settlementStatus == null) {
            return Result.error("结算单不存在");
        }
        if (!"pending".equals(settlementStatus)) {
            return Result.error("当前状态不可确认");
        }
        settlementMapper.update(null,
                new LambdaUpdateWrapper<BizSettlement>()
                        .eq(BizSettlement::getSettlementId, settlementId)
                        .set(BizSettlement::getSettlementStatus, "processing")
        );
        return Result.success();
    }

    private BigDecimal calcOutstandingAmount(SettlementListItemVO record) {
        BigDecimal total = record.getSettlementAmount() != null ? record.getSettlementAmount() : BigDecimal.ZERO;
        BigDecimal paid = record.getPaidAmount() != null ? record.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal outstanding = total.subtract(paid);
        return outstanding.compareTo(BigDecimal.ZERO) > 0 ? outstanding : BigDecimal.ZERO;
    }

    private Integer toStatDate(LocalDate date) {
        return date == null ? null : Integer.parseInt(date.format(DateTimeFormatter.BASIC_ISO_DATE));
    }

    private Result<?> validateMemberType(LoginUser loginUser, String expectedMemberType) {
        if (loginUser == null || loginUser.getMemberId() == null) {
            return Result.error("未登录");
        }
        if (!expectedMemberType.equals(loginUser.getMemberType())) {
            return Result.error("当前账号无权访问");
        }
        return null;
    }

    private SettlementBillDetailVO loadSettlementBillDetail(Long memberId, Long settlementId) {
        SettlementBillDetailVO detail = settlementMapper.selectSettlementBillDetail(memberId, settlementId);
        if (detail != null) {
            fillPayerInfo(detail);
            BizMemberPayment payment = paymentMapper.selectOne(
                    new LambdaQueryWrapper<BizMemberPayment>()
                            .eq(BizMemberPayment::getMemberId, memberId)
                            .eq(BizMemberPayment::getDelFlag, "0")
                            .orderByDesc(BizMemberPayment::getCreateTime)
                            .last("LIMIT 1")
            );
            if (payment != null) {
                detail.setPayeeEntity(payment.getAccountName());
                detail.setPayeeBank(payment.getBankName());
                detail.setPayeeAccount(payment.getAccountNumber());
            }
            detail.setItems(new ArrayList<>());
        }
        return detail;
    }

    private boolean hasOwnedSettlement(Long memberId, Long settlementId) {
        Long count = settlementMapper.countOwnedSettlement(memberId, settlementId);
        return count != null && count > 0;
    }

    private void saveAttachments(Long settlementId,
                                 String attachmentType,
                                 List<SettlementAttachmentSaveRequest.FileItem> files,
                                 LoginUser loginUser) {
        if (files == null || files.isEmpty()) {
            return;
        }
        for (SettlementAttachmentSaveRequest.FileItem file : files) {
            if (file == null || file.getOssUrl() == null || file.getOssUrl().trim().isEmpty()) {
                continue;
            }
            BizSettlementAttachment entity = new BizSettlementAttachment();
            entity.setSettlementId(settlementId);
            entity.setAttachmentType(attachmentType);
            entity.setFileName(file.getFileName());
            entity.setFileSize(file.getFileSize());
            entity.setFileType(file.getFileType());
            entity.setOssUrl(file.getOssUrl());
            entity.setRemark(file.getRemark());
            entity.setCreateBy(String.valueOf(loginUser.getMemberId()));
            entity.setUpdateBy(String.valueOf(loginUser.getMemberId()));
            entity.setDelFlag("0");
            settlementAttachmentMapper.insert(entity);
        }
    }

    private SettlementAttachmentVO toAttachmentVO(BizSettlementAttachment attachment) {
        SettlementAttachmentVO item = new SettlementAttachmentVO();
        item.setAttachmentId(attachment.getAttachmentId());
        item.setSettlementId(attachment.getSettlementId());
        item.setAttachmentType(attachment.getAttachmentType());
        item.setFileName(attachment.getFileName());
        item.setFileSize(attachment.getFileSize());
        item.setFileType(attachment.getFileType());
        item.setOssUrl(attachment.getOssUrl());
        item.setRemark(attachment.getRemark());
        item.setCreateTime(attachment.getCreateTime());
        return item;
    }

    private void fillPayerInfo(SettlementBillDetailVO detail) {
        detail.setInvoiceType(PAYER_INVOICE_TYPE);
        detail.setTaxRate(PAYER_TAX_RATE);
        detail.setInvoiceContent(PAYER_INVOICE_CONTENT);
        detail.setPayerEntity(PAYER_ENTITY);
        detail.setPayerTaxNo(PAYER_TAX_NO);
        detail.setPayerBank(PAYER_BANK);
        detail.setPayerAccount(PAYER_ACCOUNT);
        detail.setPayerAddress(PAYER_ADDRESS);
        detail.setPayerPhone(PAYER_PHONE);
    }

    private String resolveContractType(String memberType) {
        return "scriptwriter".equals(memberType) ? "text" : "video";
    }
}
