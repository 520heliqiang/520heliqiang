package com.xl.copyright.security;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.json.JSONUtil;
import com.xl.copyright.common.exception.BusinessException;
import com.xl.copyright.portal.entity.BizMember;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * 登录 Token 存储服务
 */
@Slf4j
@Service
public class LoginTokenService {

    private static final String LOGIN_TOKEN_KEY_PREFIX = "xl_copyright_out:login_tokens:";
    private static final DateTimeFormatter LOGIN_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Value("${jwt.expiration}")
    private long jwtExpirationSeconds;

    private final StringRedisTemplate loginTokenRedisTemplate;

    public LoginTokenService(@Qualifier("loginTokenRedisTemplate") StringRedisTemplate loginTokenRedisTemplate) {
        this.loginTokenRedisTemplate = loginTokenRedisTemplate;
    }

    public void storeToken(String token, BizMember member, LocalDateTime loginTime) {
        String normalizedToken = normalizeToken(token);
        try {
            LoginTokenCache tokenCache = LoginTokenCache.builder()
                    .token(normalizedToken)
                    .memberId(member.getMemberId())
                    .realName(member.getRealName())
                    .phone(member.getPhone())
                    .memberType(member.getMemberType())
                    .loginTime(formatLoginTime(loginTime))
                    .build();
            loginTokenRedisTemplate.opsForValue().set(
                    buildKey(normalizedToken),
                    JSONUtil.toJsonStr(tokenCache),
                    jwtExpirationSeconds,
                    TimeUnit.SECONDS);
        } catch (RedisSystemException e) {
            log.error("登录 Token Redis 写入失败, phone={}", member.getPhone(), e);
            throw new BusinessException("登录服务暂时不可用，请稍后重试");
        } catch (Exception e) {
            log.error("登录 Token Redis 写入异常, phone={}", member.getPhone(), e);
            throw new BusinessException("登录服务暂时不可用，请稍后重试");
        }
    }

    public LoginTokenCache getTokenCache(String token) {
        String normalizedToken = normalizeToken(token);
        try {
            String json = loginTokenRedisTemplate.opsForValue().get(buildKey(normalizedToken));
            if (json == null || json.trim().isEmpty()) {
                return null;
            }
            LoginTokenCache tokenCache = JSONUtil.toBean(json, LoginTokenCache.class);
            if (tokenCache == null || tokenCache.getToken() == null || !normalizedToken.equals(tokenCache.getToken())) {
                return null;
            }
            return tokenCache;
        } catch (RedisSystemException e) {
            log.error("登录 Token Redis 查询失败", e);
            return null;
        } catch (Exception e) {
            log.error("登录 Token Redis 反序列化失败", e);
            return null;
        }
    }

    public void deleteToken(String token) {
        deleteToken(token, null);
    }

    public void deleteToken(String token, Long memberId) {
        String normalizedToken = normalizeToken(token);
        String key = buildKey(normalizedToken);
        try {
            Boolean deleted = loginTokenRedisTemplate.delete(key);
            if (!Boolean.TRUE.equals(deleted)) {
                deleteByTokenValueOrMemberId(normalizedToken, memberId);
            }
        } catch (RedisSystemException e) {
            log.error("登录 Token Redis 删除失败", e);
            throw new BusinessException("退出登录失败，请稍后重试");
        } catch (Exception e) {
            log.error("登录 Token Redis 删除异常", e);
            throw new BusinessException("退出登录失败，请稍后重试");
        }
    }

    private String buildKey(String token) {
        return LOGIN_TOKEN_KEY_PREFIX + SecureUtil.md5(token);
    }

    private String formatLoginTime(LocalDateTime loginTime) {
        return loginTime == null ? null : LOGIN_TIME_FORMATTER.format(loginTime);
    }

    private List<String> deleteByTokenValueOrMemberId(String normalizedToken, Long memberId) {
        Set<String> candidateKeys = loginTokenRedisTemplate.keys(LOGIN_TOKEN_KEY_PREFIX + "*");
        if (candidateKeys == null || candidateKeys.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> keysToDelete = new LinkedHashSet<>();
        try {
            for (String candidateKey : candidateKeys) {
                String json = loginTokenRedisTemplate.opsForValue().get(candidateKey);
                if (json == null || json.trim().isEmpty()) {
                    continue;
                }
                LoginTokenCache tokenCache = JSONUtil.toBean(json, LoginTokenCache.class);
                if (matchesTokenCache(tokenCache, normalizedToken, memberId)) {
                    keysToDelete.add(candidateKey);
                }
            }
        } catch (Exception e) {
            log.error("登录 Token Redis 回退删除失败", e);
            return new ArrayList<>();
        }
        if (keysToDelete.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> deletedKeys = new ArrayList<>();
        for (String deleteKey : keysToDelete) {
            Boolean deleted = loginTokenRedisTemplate.delete(deleteKey);
            if (Boolean.TRUE.equals(deleted)) {
                deletedKeys.add(deleteKey);
            }
        }
        return deletedKeys;
    }

    private boolean matchesTokenCache(LoginTokenCache tokenCache, String normalizedToken, Long memberId) {
        if (tokenCache == null) {
            return false;
        }
        if (normalizedToken.equals(tokenCache.getToken())) {
            return true;
        }
        return memberId != null && memberId.equals(tokenCache.getMemberId());
    }

    private String normalizeToken(String token) {
        if (token == null) {
            throw new BusinessException("Token不能为空");
        }
        String normalized = token.trim();
        if (normalized.isEmpty()) {
            throw new BusinessException("Token不能为空");
        }
        return normalized;
    }
}
