package com.xl.copyright.portal.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xl.copyright.common.exception.BusinessException;
import com.xl.copyright.common.result.Result;
import com.xl.copyright.portal.dto.ScriptSubmissionSaveRequest;
import com.xl.copyright.portal.entity.BizScriptSubmission;
import com.xl.copyright.portal.entity.BizScriptSubmissionFile;
import com.xl.copyright.portal.mapper.BizScriptSubmissionFileMapper;
import com.xl.copyright.portal.mapper.BizScriptSubmissionMapper;
import com.xl.copyright.portal.service.AiScriptReviewService;
import com.xl.copyright.portal.service.FeishuBotMessageService;
import com.xl.copyright.portal.vo.ScriptSubmissionDetailVO;
import com.xl.copyright.portal.vo.ScriptSubmissionFileVO;
import com.xl.copyright.portal.vo.ScriptSubmissionListItemVO;
import com.xl.copyright.portal.vo.ScriptSubmissionListResultVO;
import com.xl.copyright.security.LoginUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Api(tags = "剧本投稿")
@RestController
@RequestMapping("/portal/submissions")
@RequiredArgsConstructor
public class ScriptSubmissionController {

    private static final int FILE_TYPE_MAIN = 1;
    private static final int FILE_TYPE_ATTACHMENT = 2;
    private static final int UPLOAD_STATUS_SUCCESS = 1;
    private static final int STATUS_DRAFT = 0;
    private static final int STATUS_PENDING = 1;
    private static final int STATUS_REVIEWING = 2;
    private static final int STATUS_APPROVED = 3;
    private static final int STATUS_REJECTED = 4;
    private static final int AI_REVIEW_PENDING = 0;
    private static final int AI_REVIEW_APPROVED = 1;
    private static final int AI_REVIEW_REJECTED = 2;
    private static final String MEMBER_TYPE_SCRIPTWRITER = "scriptwriter";
    private static final DateTimeFormatter FEISHU_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final BizScriptSubmissionMapper submissionMapper;
    private final BizScriptSubmissionFileMapper submissionFileMapper;
    private final AiScriptReviewService aiScriptReviewService;
    private final FeishuBotMessageService feishuBotMessageService;

    @ApiOperation("剧本投稿列表")
    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") long page,
                          @RequestParam(defaultValue = "10") long size,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false) String keyword,
                          @AuthenticationPrincipal LoginUser loginUser) {
        Result<?> authResult = validateScriptwriter(loginUser);
        if (authResult != null) {
            return authResult;
        }

        LambdaQueryWrapper<BizScriptSubmission> wrapper = baseWrapper(loginUser.getMemberId());
        if (!isBlank(keyword)) {
            wrapper.and(w -> w.like(BizScriptSubmission::getScriptName, keyword)
                    .or()
                    .like(BizScriptSubmission::getScriptCode, keyword));
        }
        wrapper.orderByDesc(BizScriptSubmission::getCreateTime);
        List<BizScriptSubmission> submissions = submissionMapper.selectList(wrapper);
        Map<Long, BizScriptSubmissionFile> mainFileMap = loadCurrentMainFileMap(submissions.stream()
                .map(BizScriptSubmission::getScriptId)
                .collect(Collectors.toList()));
        List<BizScriptSubmission> filtered = submissions.stream()
                .filter(item -> matchesStatusFilter(resolveAuditStatus(item), status))
                .collect(Collectors.toList());
        long fromIndex = Math.max((page - 1) * size, 0);
        long toIndex = Math.min(fromIndex + size, filtered.size());
        List<BizScriptSubmission> pageRecords = fromIndex >= filtered.size()
                ? Collections.emptyList()
                : filtered.subList((int) fromIndex, (int) toIndex);
        ScriptSubmissionListResultVO result = new ScriptSubmissionListResultVO();
        result.setTotal((long) filtered.size());
        result.setRecords(pageRecords.stream()
                .map(item -> toListItem(item, mainFileMap.get(item.getScriptId())))
                .collect(Collectors.toList()));
        result.setStats(buildStats(submissions, mainFileMap));
        return Result.success(result);
    }

    @ApiOperation("剧本投稿详情")
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id,
                            @AuthenticationPrincipal LoginUser loginUser) {
        Result<?> authResult = validateScriptwriter(loginUser);
        if (authResult != null) {
            return authResult;
        }

        BizScriptSubmission submission = getOwnedSubmission(id, loginUser.getMemberId());
        if (submission == null) {
            return Result.error("剧本投稿记录不存在");
        }

        List<BizScriptSubmissionFile> files = listFiles(id);
        return Result.success(toDetailVO(submission, files));
    }

    @ApiOperation("保存剧本草稿")
    @PostMapping("/draft")
    @Transactional(rollbackFor = Exception.class)
    public Result<?> saveDraft(@RequestBody ScriptSubmissionSaveRequest request,
                               @AuthenticationPrincipal LoginUser loginUser) {
        Result<?> authResult = validateScriptwriter(loginUser);
        if (authResult != null) {
            return authResult;
        }

        validateSubmitRequest(request);

        BizScriptSubmission submission = loadOrCreate(request.getScriptId(), loginUser.getMemberId());
        if (submission.getScriptId() != null && !canEdit(submission.getSubmitStatus())) {
            return Result.error("当前状态不可编辑");
        }

        fillSubmission(submission, request, loginUser.getMemberId());
        if (submission.getSubmitStatus() == null || Objects.equals(submission.getSubmitStatus(), STATUS_DRAFT)) {
            submission.setSubmitStatus(STATUS_DRAFT);
        }
        submission.setSignStatus(defaultSignStatus(submission.getSignStatus()));
        persistSubmission(submission);
        syncFiles(submission, request.getFiles(), loginUser.getMemberId(), false);
        return Result.success(submission.getScriptId());
    }

    @ApiOperation("提交剧本")
    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public Result<?> submit(@RequestBody ScriptSubmissionSaveRequest request,
                            @AuthenticationPrincipal LoginUser loginUser) {
        Result<?> authResult = validateScriptwriter(loginUser);
        if (authResult != null) {
            return authResult;
        }

        validateSubmitRequest(request);

        BizScriptSubmission submission = loadOrCreate(request.getScriptId(), loginUser.getMemberId());
        if (submission.getScriptId() != null && !canEdit(submission.getSubmitStatus())) {
            return Result.error("当前状态不可编辑");
        }

        fillSubmission(submission, request, loginUser.getMemberId());
        if (isBlank(submission.getScriptCode())) {
            submission.setScriptCode(generateScriptCode());
        }
        submission.setSubmitStatus(STATUS_PENDING);
        submission.setSignStatus(defaultSignStatus(submission.getSignStatus()));
        persistSubmission(submission);
        BizScriptSubmissionFile currentMainFile = syncFiles(submission, request.getFiles(), loginUser.getMemberId(), true);
        aiScriptReviewService.createAnalysisTask(submission, currentMainFile);
        sendScriptSubmittedMessage(submission);
        return Result.success(submission.getScriptId());
    }

    @ApiOperation("删除剧本草稿")
    @DeleteMapping("/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<?> delete(@PathVariable Long id,
                            @AuthenticationPrincipal LoginUser loginUser) {
        Result<?> authResult = validateScriptwriter(loginUser);
        if (authResult != null) {
            return authResult;
        }

        BizScriptSubmission submission = getOwnedSubmission(id, loginUser.getMemberId());
        if (submission == null) {
            return Result.error("剧本投稿记录不存在");
        }
        if (!Objects.equals(submission.getSubmitStatus(), STATUS_DRAFT)) {
            return Result.error("只能删除草稿");
        }

        submissionMapper.deleteById(id);
        submissionFileMapper.delete(new LambdaQueryWrapper<BizScriptSubmissionFile>()
                .eq(BizScriptSubmissionFile::getScriptId, id));
        return Result.success();
    }

    private ScriptSubmissionListResultVO.StatsVO buildStats(List<BizScriptSubmission> submissions,
                                                            Map<Long, BizScriptSubmissionFile> mainFileMap) {
        ScriptSubmissionListResultVO.StatsVO stats = new ScriptSubmissionListResultVO.StatsVO();
        stats.setAll((long) submissions.size());
        stats.setReviewing(submissions.stream()
                .filter(item -> "reviewing".equals(resolveAuditStatus(item)))
                .count());
        stats.setApproved(submissions.stream()
                .filter(item -> "approved".equals(resolveAuditStatus(item)))
                .count());
        stats.setRejected(submissions.stream()
                .filter(item -> "rejected".equals(resolveAuditStatus(item)))
                .count());
        return stats;
    }

    private BizScriptSubmission loadOrCreate(Long scriptId, Long memberId) {
        if (scriptId == null) {
            BizScriptSubmission submission = new BizScriptSubmission();
            submission.setMemberId(memberId);
            submission.setCreateBy(String.valueOf(memberId));
            submission.setUpdateBy(String.valueOf(memberId));
            submission.setCreateTime(LocalDateTime.now());
            submission.setUpdateTime(LocalDateTime.now());
            return submission;
        }

        BizScriptSubmission submission = getOwnedSubmission(scriptId, memberId);
        if (submission == null) {
            throw new BusinessException("剧本投稿记录不存在");
        }
        submission.setUpdateBy(String.valueOf(memberId));
        submission.setUpdateTime(LocalDateTime.now());
        return submission;
    }

    private void persistSubmission(BizScriptSubmission submission) {
        if (submission.getScriptId() == null) {
            submissionMapper.insert(submission);
        } else {
            submissionMapper.updateById(submission);
        }
    }

    private void validateSubmitRequest(ScriptSubmissionSaveRequest request) {
        if (isBlank(request.getScriptName())) {
            throw new BusinessException("请填写剧本名称");
        }
        if (request.getSubmissionLength() == null) {
            throw new BusinessException("请选择投稿篇幅");
        }
        if (request.getWorkType() == null) {
            throw new BusinessException("请选择作品类型");
        }
        if (request.getScriptType() == null) {
            throw new BusinessException("请选择剧本类型");
        }
        if (request.getAuthMode() == null) {
            throw new BusinessException("请选择授权方式");
        }
        if (isBlank(request.getAuthType())) {
            throw new BusinessException("请选择合同类型");
        }
        if (request.getScriptWordCount() == null) {
            throw new BusinessException("请填写剧本总字数");
        }
        if (isBlank(request.getScriptIntro())) {
            throw new BusinessException("请填写剧本简介");
        }
        if (isBlank(request.getAuthorName())) {
            throw new BusinessException("请填写作者姓名");
        }
        if (isBlank(request.getAuthorPenName())) {
            throw new BusinessException("请填写作者笔名");
        }
        if (isBlank(request.getAuthorIdNumber())) {
            throw new BusinessException("请填写作者身份证号");
        }
        if (request.getTotalEpisodes() == null) {
            throw new BusinessException("请填写总集数");
        }
        if (request.getGenderTarget() == null) {
            throw new BusinessException("请选择男女频");
        }
        if (request.getThemeType() == null) {
            throw new BusinessException("请选择题材类型");
        }
        if (request.getAuthNature() == null) {
            throw new BusinessException("请选择授权性质");
        }
        if (request.getSubLicenseRight() == null) {
            throw new BusinessException("请选择转授权权利");
        }
        if (request.getRightsProtection() == null) {
            throw new BusinessException("请选择维权权利");
        }
        boolean hasMainFile = request.getFiles() != null && request.getFiles().stream()
                .anyMatch(file -> file != null && Objects.equals(file.getFileType(), FILE_TYPE_MAIN) && !isBlank(file.getFileUrl()));
        if (!hasMainFile) {
            throw new BusinessException("请上传主剧本文件");
        }
    }

    private void fillSubmission(BizScriptSubmission submission, ScriptSubmissionSaveRequest request, Long memberId) {
        submission.setMemberId(memberId);
        submission.setVideoProjectId(trimToNull(request.getVideoProjectId()));
        submission.setContractId(request.getContractId());
        submission.setScriptName(trimToNull(request.getScriptName()));
        submission.setSubmissionLength(request.getSubmissionLength());
        submission.setWorkType(request.getWorkType());
        submission.setScriptType(request.getScriptType());
        submission.setAuthMode(request.getAuthMode());
        submission.setAuthType(trimToNull(request.getAuthType()));
        submission.setScriptWordCount(request.getScriptWordCount());
        submission.setScriptIntro(trimToNull(request.getScriptIntro()));
        submission.setAuthorName(trimToNull(request.getAuthorName()));
        submission.setAuthorPenName(trimToNull(request.getAuthorPenName()));
        submission.setAuthorIdNumber(trimToNull(request.getAuthorIdNumber()));
        submission.setTotalEpisodes(request.getTotalEpisodes());
        submission.setGenderTarget(request.getGenderTarget());
        submission.setThemeType(request.getThemeType());
        submission.setAuthNature(request.getAuthNature());
        submission.setSubLicenseRight(request.getSubLicenseRight());
        submission.setRightsProtection(request.getRightsProtection());
        submission.setRemark(trimToNull(request.getRemark()));
        submission.setUpdateBy(String.valueOf(memberId));
        submission.setUpdateTime(LocalDateTime.now());
    }

    private BizScriptSubmissionFile syncFiles(BizScriptSubmission submission,
                                              List<ScriptSubmissionSaveRequest.FileItem> requestFiles,
                                              Long memberId,
                                              boolean submitting) {
        List<BizScriptSubmissionFile> existingFiles = listFiles(submission.getScriptId());
        List<ScriptSubmissionSaveRequest.FileItem> safeRequestFiles = requestFiles == null ? Collections.emptyList() : requestFiles;

        ScriptSubmissionSaveRequest.FileItem mainRequest = safeRequestFiles.stream()
                .filter(file -> file != null && Objects.equals(file.getFileType(), FILE_TYPE_MAIN) && !isBlank(file.getFileUrl()))
                .findFirst()
                .orElse(null);

        BizScriptSubmissionFile currentMain = existingFiles.stream()
                .filter(file -> Objects.equals(file.getFileType(), FILE_TYPE_MAIN) && Objects.equals(file.getIsCurrent(), 1))
                .findFirst()
                .orElse(null);
        BizScriptSubmissionFile activeMainFile = currentMain;

        if (mainRequest != null) {
            if (currentMain == null || !Objects.equals(currentMain.getFileUrl(), mainRequest.getFileUrl())) {
                if (currentMain != null) {
                    currentMain.setIsCurrent(0);
                    currentMain.setUpdateBy(String.valueOf(memberId));
                    currentMain.setUpdateTime(LocalDateTime.now());
                    submissionFileMapper.updateById(currentMain);
                }

                BizScriptSubmissionFile mainFile = buildFileEntity(submission.getScriptId(), mainRequest, memberId);
                int versionNo = (submission.getLatestMainVersion() == null ? 0 : submission.getLatestMainVersion()) + 1;
                mainFile.setVersionNo(versionNo);
                mainFile.setIsCurrent(1);
                mainFile.setFileType(FILE_TYPE_MAIN);
                mainFile.setSortNo(1);
                submissionFileMapper.insert(mainFile);
                submission.setLatestMainVersion(versionNo);
                submission.setLatestMainFileId(mainFile.getFileId());
                submissionMapper.updateById(submission);
                activeMainFile = mainFile;
            } else {
                currentMain.setDisplayName(defaultText(mainRequest.getDisplayName(), currentMain.getDisplayName()));
                currentMain.setFileName(defaultText(mainRequest.getFileName(), currentMain.getFileName()));
                currentMain.setFileExt(defaultText(mainRequest.getFileExt(), currentMain.getFileExt()));
                currentMain.setFileSize(mainRequest.getFileSize() == null ? currentMain.getFileSize() : mainRequest.getFileSize());
                currentMain.setPageCount(mainRequest.getPageCount() == null ? currentMain.getPageCount() : mainRequest.getPageCount());
                currentMain.setRemark(defaultText(mainRequest.getRemark(), currentMain.getRemark()));
                currentMain.setIsCurrent(1);
                currentMain.setUpdateBy(String.valueOf(memberId));
                currentMain.setUpdateTime(LocalDateTime.now());
                submissionFileMapper.updateById(currentMain);
                if (submission.getLatestMainFileId() == null) {
                    submission.setLatestMainFileId(currentMain.getFileId());
                    submission.setLatestMainVersion(currentMain.getVersionNo());
                    submissionMapper.updateById(submission);
                }
                activeMainFile = currentMain;
            }
        } else if (submitting && currentMain == null) {
            throw new BusinessException("请上传主剧本文件");
        }

        List<BizScriptSubmissionFile> oldAttachments = existingFiles.stream()
                .filter(file -> Objects.equals(file.getFileType(), FILE_TYPE_ATTACHMENT))
                .collect(Collectors.toList());
        for (BizScriptSubmissionFile attachment : oldAttachments) {
            submissionFileMapper.deleteById(attachment.getFileId());
        }

        List<ScriptSubmissionSaveRequest.FileItem> attachments = safeRequestFiles.stream()
                .filter(file -> file != null && Objects.equals(file.getFileType(), FILE_TYPE_ATTACHMENT) && !isBlank(file.getFileUrl()))
                .collect(Collectors.toList());
        for (int i = 0; i < attachments.size(); i++) {
            BizScriptSubmissionFile attachment = buildFileEntity(submission.getScriptId(), attachments.get(i), memberId);
            attachment.setFileType(FILE_TYPE_ATTACHMENT);
            attachment.setAttachmentType(attachments.get(i).getAttachmentType() == null ? 3 : attachments.get(i).getAttachmentType());
            attachment.setVersionNo(1);
            attachment.setIsCurrent(1);
            attachment.setSortNo(attachments.get(i).getSortNo() == null ? i + 1 : attachments.get(i).getSortNo());
            submissionFileMapper.insert(attachment);
        }
        return activeMainFile;
    }

    private BizScriptSubmissionFile buildFileEntity(Long scriptId,
                                                    ScriptSubmissionSaveRequest.FileItem request,
                                                    Long memberId) {
        BizScriptSubmissionFile file = new BizScriptSubmissionFile();
        file.setScriptId(scriptId);
        file.setFileType(request.getFileType());
        file.setAttachmentType(request.getAttachmentType() == null ? 0 : request.getAttachmentType());
        file.setDisplayName(defaultText(request.getDisplayName(), request.getFileName()));
        file.setFileName(defaultText(request.getFileName(), request.getDisplayName()));
        file.setFileUrl(request.getFileUrl());
        file.setFileExt(normalizeExt(request.getFileExt(), request.getFileName(), request.getFileUrl()));
        file.setFileSize(request.getFileSize());
        file.setPageCount(request.getPageCount());
        file.setUploadStatus(UPLOAD_STATUS_SUCCESS);
        file.setUploadProgress(100);
        file.setSortNo(request.getSortNo());
        file.setRemark(trimToNull(request.getRemark()));
        file.setCreateBy(String.valueOf(memberId));
        file.setUpdateBy(String.valueOf(memberId));
        file.setCreateTime(LocalDateTime.now());
        file.setUpdateTime(LocalDateTime.now());
        return file;
    }

    private List<BizScriptSubmissionFile> listFiles(Long scriptId) {
        return submissionFileMapper.selectList(new LambdaQueryWrapper<BizScriptSubmissionFile>()
                .eq(BizScriptSubmissionFile::getScriptId, scriptId)
                .eq(BizScriptSubmissionFile::getDelFlag, "0")
                .orderByAsc(BizScriptSubmissionFile::getFileType)
                .orderByDesc(BizScriptSubmissionFile::getIsCurrent)
                .orderByAsc(BizScriptSubmissionFile::getSortNo)
                .orderByDesc(BizScriptSubmissionFile::getVersionNo)
                .orderByDesc(BizScriptSubmissionFile::getFileId));
    }

    private BizScriptSubmission getOwnedSubmission(Long id, Long memberId) {
        return submissionMapper.selectOne(new LambdaQueryWrapper<BizScriptSubmission>()
                .eq(BizScriptSubmission::getScriptId, id)
                .eq(BizScriptSubmission::getMemberId, memberId)
                .eq(BizScriptSubmission::getDelFlag, "0")
                .last("LIMIT 1"));
    }

    private LambdaQueryWrapper<BizScriptSubmission> baseWrapper(Long memberId) {
        return new LambdaQueryWrapper<BizScriptSubmission>()
                .eq(BizScriptSubmission::getMemberId, memberId)
                .eq(BizScriptSubmission::getDelFlag, "0");
    }

    private boolean matchesStatusFilter(String auditStatus, String status) {
        if (isBlank(status) || "all".equalsIgnoreCase(status)) {
            return true;
        }
        return Objects.equals(auditStatus, status.toLowerCase(Locale.ROOT));
    }

    private ScriptSubmissionListItemVO toListItem(BizScriptSubmission submission, BizScriptSubmissionFile mainFile) {
        ScriptSubmissionListItemVO vo = new ScriptSubmissionListItemVO();
        vo.setScriptId(submission.getScriptId());
        vo.setContractId(submission.getContractId());
        vo.setScriptCode(submission.getScriptCode());
        vo.setScriptName(submission.getScriptName());
        vo.setTotalEpisodes(submission.getTotalEpisodes());
        vo.setSubmitStatus(submission.getSubmitStatus());
        vo.setAuditStatus(resolveAuditStatus(submission));
        vo.setAuditStatusText(resolveAuditStatusText(submission));
        vo.setSignStatus(signStatus(submission));
        vo.setSignStatusText(signStatusText(signStatus(submission)));
        vo.setLatestMainVersion(submission.getLatestMainVersion());
        vo.setCreateTime(submission.getCreateTime());
        return vo;
    }

    private ScriptSubmissionDetailVO toDetailVO(BizScriptSubmission submission, List<BizScriptSubmissionFile> files) {
        BizScriptSubmissionFile mainFile = files.stream()
                .filter(file -> Objects.equals(file.getFileType(), FILE_TYPE_MAIN) && Objects.equals(file.getIsCurrent(), 1))
                .findFirst()
                .orElseGet(() -> files.stream()
                        .filter(file -> Objects.equals(file.getFileType(), FILE_TYPE_MAIN))
                        .findFirst()
                        .orElse(null));
        ScriptSubmissionDetailVO vo = new ScriptSubmissionDetailVO();
        vo.setScriptId(submission.getScriptId());
        vo.setScriptCode(submission.getScriptCode());
        vo.setVideoProjectId(submission.getVideoProjectId());
        vo.setContractId(submission.getContractId());
        vo.setScriptName(submission.getScriptName());
        vo.setSubmissionLength(submission.getSubmissionLength());
        vo.setWorkType(submission.getWorkType());
        vo.setScriptType(submission.getScriptType());
        vo.setAuthMode(submission.getAuthMode());
        vo.setAuthType(submission.getAuthType());
        vo.setScriptWordCount(submission.getScriptWordCount());
        vo.setScriptIntro(submission.getScriptIntro());
        vo.setAuthorName(submission.getAuthorName());
        vo.setAuthorPenName(submission.getAuthorPenName());
        vo.setAuthorIdNumber(submission.getAuthorIdNumber());
        vo.setTotalEpisodes(submission.getTotalEpisodes());
        vo.setGenderTarget(submission.getGenderTarget());
        vo.setThemeType(submission.getThemeType());
        vo.setAuthNature(submission.getAuthNature());
        vo.setSubLicenseRight(submission.getSubLicenseRight());
        vo.setRightsProtection(submission.getRightsProtection());
        vo.setSubmitStatus(submission.getSubmitStatus());
        vo.setAuditOpinion(submission.getAuditOpinion());
        vo.setRejectDetails(submission.getRejectDetails());
        vo.setAuditStatus(resolveAuditStatus(submission));
        vo.setAuditStatusText(resolveAuditStatusText(submission));
        String signStatus = signStatus(submission);
        vo.setSignStatus(signStatus);
        vo.setSignStatusText(signStatusText(signStatus));
        vo.setCurrentStep(resolveStep(submission.getSubmitStatus(), signStatus));
        vo.setEditable(canEdit(submission.getSubmitStatus()));
        vo.setRemark(submission.getRemark());
        vo.setLatestMainVersion(submission.getLatestMainVersion());
        vo.setCreateTime(submission.getCreateTime());
        vo.setUpdateTime(submission.getUpdateTime());
        vo.setFiles(files.stream().map(this::toFileVO).collect(Collectors.toList()));
        return vo;
    }

    private Map<Long, BizScriptSubmissionFile> loadCurrentMainFileMap(List<Long> scriptIds) {
        if (scriptIds == null || scriptIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<BizScriptSubmissionFile> files = submissionFileMapper.selectList(new LambdaQueryWrapper<BizScriptSubmissionFile>()
                .in(BizScriptSubmissionFile::getScriptId, scriptIds)
                .eq(BizScriptSubmissionFile::getDelFlag, "0")
                .eq(BizScriptSubmissionFile::getFileType, FILE_TYPE_MAIN)
                .orderByDesc(BizScriptSubmissionFile::getIsCurrent)
                .orderByDesc(BizScriptSubmissionFile::getVersionNo)
                .orderByDesc(BizScriptSubmissionFile::getFileId));
        Map<Long, BizScriptSubmissionFile> result = new HashMap<>();
        for (BizScriptSubmissionFile file : files) {
            result.putIfAbsent(file.getScriptId(), file);
        }
        return result;
    }

    private ScriptSubmissionFileVO toFileVO(BizScriptSubmissionFile file) {
        ScriptSubmissionFileVO vo = new ScriptSubmissionFileVO();
        vo.setFileId(file.getFileId());
        vo.setFileType(file.getFileType());
        vo.setAttachmentType(file.getAttachmentType());
        vo.setVersionNo(file.getVersionNo());
        vo.setIsCurrent(file.getIsCurrent());
        vo.setDisplayName(file.getDisplayName());
        vo.setFileName(file.getFileName());
        vo.setFileUrl(file.getFileUrl());
        vo.setFileExt(file.getFileExt());
        vo.setFileSize(file.getFileSize());
        vo.setPageCount(file.getPageCount());
        vo.setUploadStatus(file.getUploadStatus());
        vo.setUploadProgress(file.getUploadProgress());
        vo.setSortNo(file.getSortNo());
        vo.setRemark(file.getRemark());
        vo.setAiRequestId(file.getAiRequestId());
        vo.setAiReviewStatus(file.getAiReviewStatus());
        vo.setAiReviewMessage(file.getAiReviewMessage());
        vo.setAiReviewResult(file.getAiReviewResult());
        vo.setAiSubmitTime(file.getAiSubmitTime());
        vo.setAiLastQueryTime(file.getAiLastQueryTime());
        vo.setAiResultTime(file.getAiResultTime());
        return vo;
    }

    private Result<?> validateScriptwriter(LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error(401, "未登录");
        }
        if (!MEMBER_TYPE_SCRIPTWRITER.equals(loginUser.getMemberType())) {
            return Result.error(403, "仅剧本方账号可访问剧本投稿");
        }
        return null;
    }

    private boolean canEdit(Integer submitStatus) {
        return submitStatus == null || Objects.equals(submitStatus, STATUS_DRAFT) || Objects.equals(submitStatus, STATUS_REJECTED);
    }

    private boolean isReviewing(Integer submitStatus) {
        return Objects.equals(submitStatus, STATUS_PENDING) || Objects.equals(submitStatus, STATUS_REVIEWING);
    }

    private boolean isApproved(Integer submitStatus) {
        return Objects.equals(submitStatus, STATUS_APPROVED);
    }

    private String auditStatus(Integer submitStatus) {
        if (Objects.equals(submitStatus, STATUS_DRAFT)) {
            return "draft";
        }
        if (Objects.equals(submitStatus, STATUS_REJECTED)) {
            return "rejected";
        }
        if (isApproved(submitStatus)) {
            return "approved";
        }
        return "reviewing";
    }

    private String resolveAuditStatus(BizScriptSubmission submission) {
        return auditStatus(submission.getSubmitStatus());
    }

    private String auditStatusText(Integer submitStatus) {
        if (Objects.equals(submitStatus, STATUS_DRAFT)) {
            return "草稿";
        }
        if (Objects.equals(submitStatus, STATUS_PENDING)) {
            return "待审核";
        }
        if (Objects.equals(submitStatus, STATUS_REVIEWING)) {
            return "审核中";
        }
        if (Objects.equals(submitStatus, STATUS_REJECTED)) {
            return "未通过";
        }
        return "审核通过";
    }

    private String resolveAuditStatusText(BizScriptSubmission submission) {
        return auditStatusText(submission.getSubmitStatus());
    }

    private String signStatus(BizScriptSubmission submission) {
        return defaultSignStatus(submission.getSignStatus());
    }

    private String signStatusText(String signStatus) {
        if ("signed".equals(signStatus)) {
            return "已签约";
        }
        if ("pending".equals(signStatus)) {
            return "待签约";
        }
        return "未签约";
    }

    private int resolveStep(Integer submitStatus, String signStatus) {
        if (Objects.equals(submitStatus, STATUS_DRAFT)) {
            return 1;
        }
        if ("signed".equals(signStatus)) {
            return 5;
        }
        if ("pending".equals(signStatus)
                || Objects.equals(submitStatus, STATUS_APPROVED)) {
            return 4;
        }
        if (Objects.equals(submitStatus, STATUS_PENDING)
                || Objects.equals(submitStatus, STATUS_REVIEWING)
                || Objects.equals(submitStatus, STATUS_REJECTED)) {
            return 3;
        }
        return 2;
    }

    private String generateScriptCode() {
        return "SP-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-" + ThreadLocalRandom.current().nextInt(1000, 10000);
    }

    private String defaultSignStatus(String signStatus) {
        return isBlank(signStatus) ? "unsigned" : signStatus;
    }

    private String normalizeExt(String ext, String fileName, String fileUrl) {
        if (!isBlank(ext)) {
            return ext.startsWith(".") ? ext.toLowerCase(Locale.ROOT) : "." + ext.toLowerCase(Locale.ROOT);
        }
        String source = !isBlank(fileName) ? fileName : fileUrl;
        if (isBlank(source) || !source.contains(".")) {
            return null;
        }
        return source.substring(source.lastIndexOf(".")).toLowerCase(Locale.ROOT);
    }

    private String defaultText(String value, String fallback) {
        return isBlank(value) ? fallback : value;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void sendScriptSubmittedMessage(BizScriptSubmission submission) {
        feishuBotMessageService.sendScriptSubmittedMessage(
                submission.getScriptName(),
                scriptTypeLabel(submission.getScriptType()),
                submissionLengthLabel(submission.getSubmissionLength()),
                formatFeishuTime(submission.getUpdateTime()));
    }

    private String scriptTypeLabel(Integer value) {
        if (value == null) {
            return "-";
        }
        switch (value) {
            case 1:
                return "真人剧";
            case 2:
                return "AI漫剧";
            case 3:
                return "AI真人剧";
            default:
                return String.valueOf(value);
        }
    }

    private String submissionLengthLabel(Integer value) {
        if (value == null) {
            return "-";
        }
        switch (value) {
            case 1:
                return "一卡";
            case 2:
                return "二卡";
            case 3:
                return "完本";
            default:
                return String.valueOf(value);
        }
    }

    private String formatFeishuTime(LocalDateTime value) {
        return value == null ? "-" : FEISHU_TIME_FORMATTER.format(value);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
