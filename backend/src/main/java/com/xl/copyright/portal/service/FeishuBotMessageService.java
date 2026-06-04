package com.xl.copyright.portal.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import cn.hutool.json.JSONObject;
import com.xl.copyright.config.FeishuBotProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeishuBotMessageService {

    private final FeishuBotProperties properties;

    public void sendDramaSubmittedMessage(String movieName, String movieType, String gender, String submissionTime) {
        JSONObject templateVariable = JSONUtil.createObj()
                .set("movieName", StrUtil.blankToDefault(movieName, "-"))
                .set("movieType", StrUtil.blankToDefault(movieType, "-"))
                .set("gender", StrUtil.blankToDefault(gender, "-"))
                .set("submissionTime", StrUtil.blankToDefault(submissionTime, "-"));
        sendTemplateCard(properties.getDramaCardTemplateId(), templateVariable, "短剧提交通知");
    }

    public void sendScriptSubmittedMessage(String scriptName, String scriptType, String submissionLength, String submissionTime) {
        JSONObject templateVariable = JSONUtil.createObj()
                .set("scriptName", StrUtil.blankToDefault(scriptName, "-"))
                .set("scriptType", StrUtil.blankToDefault(scriptType, "-"))
                .set("submissionLength", StrUtil.blankToDefault(submissionLength, "-"))
                .set("submissionTime", StrUtil.blankToDefault(submissionTime, "-"));
        sendTemplateCard(properties.getScriptCardTemplateId(), templateVariable, "剧本提交通知");
    }

    private void sendTemplateCard(String templateId, JSONObject templateVariable, String scene) {
        if (StrUtil.isBlank(properties.getWebhook()) || StrUtil.isBlank(templateId)) {
            log.warn("{}飞书配置缺失，跳过发送", scene);
            return;
        }

        JSONObject data = JSONUtil.createObj()
                .set("template_id", templateId)
                .set("template_variable", templateVariable);
        JSONObject card = JSONUtil.createObj()
                .set("type", "template")
                .set("data", data);
        JSONObject payload = JSONUtil.createObj()
                .set("msg_type", "interactive")
                .set("card", card);

        try (HttpResponse response = HttpRequest.post(properties.getWebhook())
                .header("Content-Type", "application/json;charset=UTF-8")
                .body(payload.toString())
                .timeout(properties.getTimeoutMillis())
                .execute()) {
            log.info("{}飞书发送结果: status={}, body={}", scene, response.getStatus(), response.body());
        } catch (Exception e) {
            log.error("{}飞书发送失败", scene, e);
        }
    }
}
