package com.xl.copyright.common.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xl.copyright.common.exception.BusinessException;
import com.xl.copyright.config.EsignProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * e签宝 API 客户端
 * 鉴权方式：OAuthToken（缓存 Redis，有效期 110 分钟）
 */
@Slf4j
@Service
public class EsignClient {

    private static final String TOKEN_REDIS_KEY = "esign:access_token";
    private static final int TOKEN_EXPIRE_MINUTES = 110;

    private final EsignProperties props;
    private final StringRedisTemplate redisTemplate;

    public EsignClient(EsignProperties props,
                       @Qualifier("defaultStringRedisTemplate") StringRedisTemplate redisTemplate) {
        this.props = props;
        this.redisTemplate = redisTemplate;
    }

    // ─── Token 管理 ─────────────────────────────────────────────────────────

    /**
     * 获取访问令牌（优先从 Redis 取缓存）
     */
    public String getAccessToken() {
        String cached = redisTemplate.opsForValue().get(TOKEN_REDIS_KEY);
        if (StrUtil.isNotBlank(cached)) {
            return cached;
        }
        return refreshToken();
    }

    private String refreshToken() {
        String url = props.getHost() + "/v1/oauth2/access_token"
                + "?appId=" + props.getAppId()
                + "&secret=" + props.getAppSecret()
                + "&grantType=client_credentials";
        try {
            String body = HttpRequest.get(url)
                    .header("Content-Type", "application/json;charset=UTF-8")
                    .execute().body();
            JSONObject resp = JSONUtil.parseObj(body);
            if (resp.getInt("code") != 0) {
                throw new BusinessException("e签宝获取Token失败: " + resp.getStr("message"));
            }
            String token = resp.getByPath("data.token", String.class);
            redisTemplate.opsForValue().set(TOKEN_REDIS_KEY, token, TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
            log.info("[Esign] Token刷新成功");
            return token;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("e签宝Token请求异常: " + e.getMessage());
        }
    }

    // ─── API 调用 ────────────────────────────────────────────────────────────

    /**
     * 获取指定签署方的签署链接
     *
     * @param flowId  e签宝签署流程ID
     * @param phone   签署方手机号
     * @param urlType 1=PC端链接；2=H5链接
     * @return signUrl
     */
    /**
     * 获取指定签署方的签署链接（用手机号匹配 e签宝账号）
     *
     * @param flowId  e签宝签署流程ID
     * @param phone   签署方手机号
     * @return signUrl
     */
    public String getSignerUrl(String flowId, String phone) {
        String url = props.getHost() + "/v3/sign-flow/" + flowId + "/sign-url";
        JSONObject body = JSONUtil.createObj()
                .set("urlType", 2)
                .set("needLogin", false)
                .set("clientType", "ALL")
                .set("operator", JSONUtil.createObj().set("psnAccount", phone));
        String respBody = post(url, body.toString());
        JSONObject resp = JSONUtil.parseObj(respBody);
        if (resp.getInt("code") != 0) {
            throw new BusinessException("获取签署链接失败: " + resp.getStr("message"));
        }
        JSONObject data = resp.getJSONObject("data");
        String signUrl = data.getStr("shortUrl");
        if (signUrl == null) signUrl = data.getStr("signingUrl");
        if (signUrl == null) signUrl = data.getStr("url");
        return signUrl;
    }

    /**
     * 查询签署流程详情
     * signFlowStatus: 1=签署中 2=已完成 3=已撤销 5=已过期 7=已拒签
     */
    public JSONObject getFlowDetail(String flowId) {
        String url = props.getHost() + "/v3/sign-flow/" + flowId + "/detail";
        String respBody = get(url);
        JSONObject resp = JSONUtil.parseObj(respBody);
        if (resp.getInt("code") != 0) {
            throw new BusinessException("查询流程失败: " + resp.getStr("message"));
        }
        return resp.getJSONObject("data");
    }

    /**
     * 获取已签署文件下载URL
     */
    public String getFileDownloadUrl(String flowId) {
        String url = props.getHost() + "/v3/sign-flow/" + flowId + "/file-download-url";
        String respBody = get(url);
        JSONObject resp = JSONUtil.parseObj(respBody);
        if (resp.getInt("code") != 0) {
            throw new BusinessException("获取下载链接失败: " + resp.getStr("message"));
        }
        // 返回第一个文档的下载URL
        return resp.getByPath("data.docs[0].fileDownloadUrl", String.class);
    }

    // ─── HTTP 工具 ───────────────────────────────────────────────────────────

    private String post(String url, String jsonBody) {
        String body = doPost(url, jsonBody, getAccessToken());
        JSONObject resp = JSONUtil.parseObj(body);
        if (isTokenError(resp)) {
            log.warn("[Esign] Token失效(code={} msg={})，清缓存后重试", resp.getInt("code"), resp.getStr("message"));
            redisTemplate.delete(TOKEN_REDIS_KEY);
            body = doPost(url, jsonBody, refreshToken());
        }
        return body;
    }

    private String get(String url) {
        String body = doGet(url, getAccessToken());
        JSONObject resp = JSONUtil.parseObj(body);
        if (isTokenError(resp)) {
            log.warn("[Esign] Token失效(code={} msg={})，清缓存后重试", resp.getInt("code"), resp.getStr("message"));
            redisTemplate.delete(TOKEN_REDIS_KEY);
            body = doGet(url, refreshToken());
        }
        return body;
    }

    private String doPost(String url, String jsonBody, String token) {
        try {
            return HttpRequest.post(url)
                    .header("X-Tsign-Open-App-Id", props.getAppId())
                    .header("X-Tsign-Open-Token", token)
                    .header("Content-Type", "application/json;charset=UTF-8")
                    .body(jsonBody)
                    .execute().body();
        } catch (Exception e) {
            throw new BusinessException("e签宝请求异常: " + e.getMessage());
        }
    }

    private String doGet(String url, String token) {
        try {
            return HttpRequest.get(url)
                    .header("X-Tsign-Open-App-Id", props.getAppId())
                    .header("X-Tsign-Open-Token", token)
                    .header("Content-Type", "application/json;charset=UTF-8")
                    .execute().body();
        } catch (Exception e) {
            throw new BusinessException("e签宝请求异常: " + e.getMessage());
        }
    }

    /** Token 相关错误：code 以 5000 开头，或 message 中含 token（不区分大小写） */
    private boolean isTokenError(JSONObject resp) {
        Integer code = resp.getInt("code");
        if (code == null || code == 0) return false;
        String msg = StrUtil.nullToEmpty(resp.getStr("message")).toLowerCase();
        return code.toString().startsWith("5000") || msg.contains("token");
    }
}
