package com.xl.copyright.portal.service;

import cn.hutool.core.io.resource.BytesResource;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xl.copyright.common.exception.BusinessException;
import com.xl.copyright.config.AiScriptReviewProperties;
import com.xl.copyright.portal.entity.BizScriptSubmission;
import com.xl.copyright.portal.entity.BizScriptSubmissionFile;
import com.xl.copyright.portal.mapper.BizScriptSubmissionFileMapper;
import com.xl.copyright.portal.mapper.BizScriptSubmissionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiScriptReviewService {

    private static final int FILE_TYPE_MAIN = 1;
    private static final int SUCCESS_CODE = 1000;
    private static final int STATUS_PENDING = 0;
    private static final int STATUS_SUCCESS = 1;
    private static final int STATUS_FAILED = 2;
    private static final int SUBMIT_STATUS_REJECTED = 4;
    private static final int CODE_REQUEST_NOT_FOUND = 1005;

    private final AiScriptReviewProperties properties;
    private final BizScriptSubmissionFileMapper submissionFileMapper;
    private final BizScriptSubmissionMapper submissionMapper;

    public void createAnalysisTask(BizScriptSubmission submission, BizScriptSubmissionFile file) {
        if (!properties.isEnabled() || submission == null || file == null || file.getFileId() == null) {
            return;
        }
        validateConfig();
        if (StrUtil.isBlank(file.getFileUrl())) {
            throw new BusinessException("剧本文件地址不能为空");
        }

        byte[] bytes;
        try {
            bytes = HttpUtil.downloadBytes(file.getFileUrl());
        } catch (Exception e) {
            log.error("下载剧本文件失败, fileId={}, url={}", file.getFileId(), file.getFileUrl(), e);
            throw new BusinessException("下载剧本文件失败，请稍后重试");
        }

        JSONObject response = executeCreateRequest(submission, file, bytes);
        Integer code = response.getInt("code");
        if (!Objects.equals(code, SUCCESS_CODE)) {
            String msg = response.getStr("msg");
            throw new BusinessException("创建剧本分析任务失败" + (StrUtil.isBlank(msg) ? "" : "：" + msg));
        }

        String requestId = response.getByPath("data.request_id", String.class);
        if (StrUtil.isBlank(requestId)) {
            throw new BusinessException("创建剧本分析任务失败：未返回 request_id");
        }

        file.setAiRequestId(requestId);
        file.setAiReviewStatus(STATUS_PENDING);
        file.setAiReviewMessage(null);
        file.setAiReviewResult(null);
        file.setAiSubmitTime(LocalDateTime.now());
        file.setAiLastQueryTime(null);
        file.setAiResultTime(null);
        submissionFileMapper.updateById(file);
    }

    @Scheduled(cron = "${ai-script-review.poll-cron:0 0/30 * * * ?}")
    public void syncPendingResults() {
        if (!properties.isEnabled() || StrUtil.isBlank(properties.getApiKey())) {
            return;
        }

        List<BizScriptSubmissionFile> pendingFiles = submissionFileMapper.selectList(
                new LambdaQueryWrapper<BizScriptSubmissionFile>()
                        .eq(BizScriptSubmissionFile::getDelFlag, "0")
                        .eq(BizScriptSubmissionFile::getFileType, FILE_TYPE_MAIN)
                        .isNotNull(BizScriptSubmissionFile::getAiRequestId)
                        .and(wrapper -> wrapper.isNull(BizScriptSubmissionFile::getAiReviewResult)
                                .or()
                                .eq(BizScriptSubmissionFile::getAiReviewResult, ""))
                        .orderByAsc(BizScriptSubmissionFile::getUpdateTime)
        );

        for (int i = 0; i < pendingFiles.size(); i++) {
            BizScriptSubmissionFile file = pendingFiles.get(i);
            try {
                fetchAnalysisResult(file);
            } catch (Exception e) {
                log.error("查询 AI 剧本评审结果失败, fileId={}, requestId={}", file.getFileId(), file.getAiRequestId(), e);
            }
            if (i < pendingFiles.size() - 1) {
                ThreadUtil.sleep(1000);
            }
        }
    }

    private void fetchAnalysisResult(BizScriptSubmissionFile file) {
        JSONObject response = executeResultRequest(file.getAiRequestId());
        Integer code = response.getInt("code");
        String msg = response.getStr("msg");

        file.setAiLastQueryTime(LocalDateTime.now());
        if (Objects.equals(code, SUCCESS_CODE)) {
            Object report = response.getByPath("data.report");
            String reviewResult = toReviewResult(report);
            if (StrUtil.isNotBlank(reviewResult)) {
                file.setAiReviewStatus(STATUS_SUCCESS);
                file.setAiReviewResult(reviewResult);
                file.setAiReviewMessage(null);
                file.setAiResultTime(LocalDateTime.now());
            } else {
                file.setAiReviewStatus(STATUS_FAILED);
                file.setAiReviewMessage("评审结果为空");
                markSubmissionRejected(file, file.getAiReviewMessage());
            }
        } else if (Objects.equals(code, CODE_REQUEST_NOT_FOUND)) {
            file.setAiReviewStatus(STATUS_FAILED);
            file.setAiReviewMessage(StrUtil.blankToDefault(msg, "未找到请求记录"));
            file.setAiResultTime(LocalDateTime.now());
            markSubmissionRejected(file, file.getAiReviewMessage());
        } else {
            file.setAiReviewStatus(STATUS_FAILED);
            file.setAiReviewMessage(StrUtil.blankToDefault(msg, "评审失败"));
            file.setAiResultTime(LocalDateTime.now());
            markSubmissionRejected(file, file.getAiReviewMessage());
        }
        log.info("查询 AI 剧本评审结果成功, fileId={}, requestId={}, code={}, msg={}, response={}",
                file.getFileId(), file.getAiRequestId(), code, msg, response.toString());
        submissionFileMapper.updateById(file);
    }

    private void markSubmissionRejected(BizScriptSubmissionFile file, String reason) {
        if (file == null || file.getScriptId() == null) {
            return;
        }
        BizScriptSubmission submission = submissionMapper.selectById(file.getScriptId());
        if (submission == null) {
            return;
        }
        submission.setSubmitStatus(SUBMIT_STATUS_REJECTED);
        submission.setRemark(reason);
        submission.setUpdateBy("system");
        submission.setUpdateTime(LocalDateTime.now());
        submissionMapper.updateById(submission);
    }

    private JSONObject executeCreateRequest(BizScriptSubmission submission,
                                            BizScriptSubmissionFile file,
                                            byte[] bytes) {
        String seq = buildSeq(submission, file);
        String fileName = resolveFileName(file);
        HttpResponse response = HttpRequest.post(properties.getCreateUrl())
                .header("Authorization", "Bearer " + properties.getApiKey())
                .form("file", new BytesResource(bytes, fileName))
                .form("seq", seq)
                .form("src", properties.getSrc())
                .form("pricing", properties.getPricing())
                .form("character_type", properties.getCharacterType())
                .timeout(properties.getTimeoutMillis())
                .execute();
        return parseResponse(response, "创建剧本分析任务");
    }

    private JSONObject executeResultRequest(String requestId) {
        HttpResponse response = HttpRequest.post(properties.getResultUrl())
                .header("Authorization", "Bearer " + properties.getApiKey())
                .header("content-type", "application/json")
                .body(JSONUtil.createObj().set("request_id", requestId).toString())
                .timeout(properties.getTimeoutMillis())
                .execute();
        return parseResponse(response, "查询剧本分析结果", true);
    }

    private JSONObject parseResponse(HttpResponse response, String action) {
        return parseResponse(response, action, false);
    }

    private JSONObject parseResponse(HttpResponse response, String action, boolean parseErrorBody) {
        String body = response.body();
        if (response.getStatus() < 200 || response.getStatus() >= 300) {
            log.error("{}接口调用失败, status={}, body={}", action, response.getStatus(), body);
            if (parseErrorBody && StrUtil.isNotBlank(body)) {
                try {
                    return JSONUtil.parseObj(body);
                } catch (Exception e) {
                    log.error("{}错误响应返回非 JSON 内容: {}", action, body, e);
                }
            }
            throw new BusinessException(action + "失败，请稍后重试");
        }
        try {
            return JSONUtil.parseObj(body);
        } catch (Exception e) {
            log.error("{}返回非 JSON 内容: {}", action, body, e);
            throw new BusinessException(action + "失败，返回结果无法解析");
        }
    }

    private String buildSeq(BizScriptSubmission submission, BizScriptSubmissionFile file) {
        String base = StrUtil.blankToDefault(submission.getScriptCode(), "SCRIPT-" + submission.getScriptId());
        return base + "-V" + (file.getVersionNo() == null ? 1 : file.getVersionNo());
    }

    private String resolveFileName(BizScriptSubmissionFile file) {
        String fileName = StrUtil.blankToDefault(file.getFileName(), file.getDisplayName());
        if (StrUtil.isBlank(fileName)) {
            String suffix = StrUtil.blankToDefault(file.getFileExt(), ".txt");
            if (!StrUtil.startWith(suffix, ".")) {
                suffix = "." + suffix;
            }
            return "script" + suffix;
        }
        return fileName;
    }

    private String toReviewResult(Object report) {
        if (report == null) {
            return null;
        }
        if (report instanceof CharSequence) {
            return report.toString();
        }
        return JSONUtil.toJsonStr(report);
    }

    private void validateConfig() {
        if (StrUtil.isBlank(properties.getApiKey())) {
            throw new BusinessException("AI 剧本评审配置缺失：apiKey 不能为空");
        }
        if (StrUtil.isBlank(properties.getCreateUrl()) || StrUtil.isBlank(properties.getResultUrl())) {
            throw new BusinessException("AI 剧本评审配置缺失：接口地址不能为空");
        }
    }
}
