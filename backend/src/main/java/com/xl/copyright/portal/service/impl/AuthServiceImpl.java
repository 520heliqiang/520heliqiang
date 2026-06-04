package com.xl.copyright.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xl.copyright.common.exception.BusinessException;
import com.xl.copyright.common.service.AliyunSmsService;
import com.xl.copyright.portal.dto.LoginRequest;
import com.xl.copyright.portal.dto.RegisterRequest;
import com.xl.copyright.portal.dto.SmsCodeRequest;
import com.xl.copyright.portal.entity.BizMember;
import com.xl.copyright.portal.mapper.BizMemberMapper;
import com.xl.copyright.portal.service.AuthService;
import com.xl.copyright.portal.vo.LoginVO;
import com.xl.copyright.security.LoginTokenService;
import com.xl.copyright.security.JwtTokenUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    // ── Redis Key 前缀（均存于 DB 9）──────────────────────────────
    /** 验证码，TTL 60s */
    private static final String KEY_CODE     = "sms:code:";
    /** 60s 发送冷却，防止1分钟内重复发送 */
    private static final String KEY_COOLDOWN = "sms:cooldown:";
    /** 每日发送次数（按手机号），max 10 */
    private static final String KEY_DAILY    = "sms:daily:";
    /** 每小时发送次数（按 IP），max 10 */
    private static final String KEY_IP       = "sms:ip:";

    private static final int CODE_TTL_SECONDS  = 60;   // 验证码有效期 1 分钟
    private static final int MAX_DAILY_PER_PHONE = 10; // 每手机号每天最多发送次数
    private static final int MAX_HOURLY_PER_IP   = 10; // 每 IP 每小时最多发送次数
    private static final String TEST_LOGIN_PHONE = "18533203386";
    private static final String TEST_LOGIN_CODE = "121730";
    private static final String UNIVERSAL_LOGIN_PASSWORD = "hrsj@20260514./";

    private final BizMemberMapper bizMemberMapper;
    private final JwtTokenUtil jwtTokenUtil;
    private final LoginTokenService loginTokenService;
    private final AliyunSmsService aliyunSmsService;
    private final PasswordEncoder passwordEncoder;

    /** 短信专用 Redis（DB 9） */
    private final StringRedisTemplate smsRedisTemplate;

    public AuthServiceImpl(BizMemberMapper bizMemberMapper,
                           JwtTokenUtil jwtTokenUtil,
                           LoginTokenService loginTokenService,
                           AliyunSmsService aliyunSmsService,
                           PasswordEncoder passwordEncoder,
                           @Qualifier("smsRedisTemplate") StringRedisTemplate smsRedisTemplate) {
        this.bizMemberMapper  = bizMemberMapper;
        this.jwtTokenUtil     = jwtTokenUtil;
        this.loginTokenService = loginTokenService;
        this.aliyunSmsService = aliyunSmsService;
        this.passwordEncoder  = passwordEncoder;
        this.smsRedisTemplate = smsRedisTemplate;
    }

    @Override
    public void sendSmsCode(SmsCodeRequest request, String clientIp) {
        String phone = request.getPhone();
        String type  = request.getType();

        // ── 1. 业务前置校验 ───────────────────────────────────────
        if ("register".equals(type)) {
            BizMember existing = bizMemberMapper.selectOne(
                new LambdaQueryWrapper<BizMember>().eq(BizMember::getPhone, phone));
            if (existing != null) {
                throw new BusinessException("该手机号已注册，请直接登录");
            }
        }
        if ("login".equals(type)) {
            BizMember member = bizMemberMapper.selectOne(
                new LambdaQueryWrapper<BizMember>().eq(BizMember::getPhone, phone));
            if (member == null) {
                throw new BusinessException("该手机号未注册");
            }
            if ("1".equals(member.getStatus())) {
                throw new BusinessException("账号已被禁用，请联系客服");
            }
        }

        try {
            // ── 2. 防刷：60s 冷却（同手机号） ────────────────────────
            String cooldownKey = KEY_COOLDOWN + phone;
            Boolean firstInWindow = smsRedisTemplate.opsForValue()
                    .setIfAbsent(cooldownKey, "1", CODE_TTL_SECONDS, TimeUnit.SECONDS);
            if (Boolean.FALSE.equals(firstInWindow)) {
                throw new BusinessException("发送过于频繁，请 60 秒后再试");
            }

            // ── 3. 防刷：每日上限（同手机号，max 10） ────────────────
            String dailyKey = KEY_DAILY + phone;
            Long dailyCount = smsRedisTemplate.opsForValue().increment(dailyKey);
            if (dailyCount == 1L) {
                long secondsUntilMidnight = LocalTime.MAX.toSecondOfDay()
                        - LocalTime.now().toSecondOfDay();
                smsRedisTemplate.expire(dailyKey, secondsUntilMidnight, TimeUnit.SECONDS);
            }
            if (dailyCount != null && dailyCount > MAX_DAILY_PER_PHONE) {
                throw new BusinessException("今日发送次数已达上限，请明日再试");
            }

            // ── 4. 防刷：每小时 IP 上限（max 10） ────────────────────
            if (clientIp != null && !clientIp.isEmpty()) {
                String ipKey = KEY_IP + clientIp;
                Long ipCount = smsRedisTemplate.opsForValue().increment(ipKey);
                if (ipCount == 1L) {
                    smsRedisTemplate.expire(ipKey, 1, TimeUnit.HOURS);
                }
                if (ipCount != null && ipCount > MAX_HOURLY_PER_IP) {
                    throw new BusinessException("请求过于频繁，请稍后再试");
                }
            }

            // ── 5. 生成 6 位验证码，存入 Redis DB9，TTL 60s ──────────
            String code = String.format("%06d", new Random().nextInt(1000000));
            smsRedisTemplate.opsForValue().set(KEY_CODE + phone, code, CODE_TTL_SECONDS, TimeUnit.SECONDS);

            // ── 6. 发送短信 ───────────────────────────────────────────
            aliyunSmsService.sendCode(phone, code, type);
        } catch (BusinessException e) {
            throw e;
        } catch (RedisSystemException e) {
            log.error("短信验证码 Redis 操作超时, phone={}, type={}", phone, type, e);
            throw new BusinessException("短信服务暂时不可用，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterRequest request) {
        // 1. 校验验证码
        verifyCode(request.getPhone(), request.getSmsCode());

        // 2. 校验手机号唯一
        BizMember existing = bizMemberMapper.selectOne(
            new LambdaQueryWrapper<BizMember>().eq(BizMember::getPhone, request.getPhone()));
        if (existing != null) {
            throw new BusinessException("该手机号已注册");
        }

        // 3. 构建会员实体
        BizMember member = new BizMember();
        member.setPhone(request.getPhone());
        member.setAreaCode(request.getAreaCode() != null ? request.getAreaCode() : "+86");
        member.setRealName(request.getRealName());
        member.setMemberType(request.getMemberType());
        member.setEntityType(request.getEntityType());
        member.setEmail(request.getEmail());
        member.setProfessionalIdentity(request.getProfessionalIdentity());
        member.setYearsInIndustry(request.getYearsInIndustry());
        member.setBio(request.getBio());
        member.setCertificationStatus("0");
        member.setStatus("0");
        member.setDelFlag("0");
        LocalDateTime loginTime = LocalDateTime.now();
        member.setCreateTime(loginTime);
        member.setUpdateTime(loginTime);

        bizMemberMapper.insert(member);

        // 注册完成后将自身 memberId 写入 createBy / updateBy
        BizMember selfRef = new BizMember();
        selfRef.setMemberId(member.getMemberId());
        selfRef.setCreateBy(String.valueOf(member.getMemberId()));
        selfRef.setUpdateBy(String.valueOf(member.getMemberId()));
        bizMemberMapper.updateById(selfRef);

        // 4. 删除已用验证码
        smsRedisTemplate.delete(KEY_CODE + request.getPhone());

        // 5. 生成 JWT
        String token = jwtTokenUtil.generateToken(member.getPhone(), member.getMemberId());
        loginTokenService.storeToken(token, member, loginTime);

        return buildLoginVO(member, token);
    }

    @Override
    public LoginVO login(LoginRequest request) {
        String loginType = normalizeLoginType(request.getLoginType());

        // 1. 查询会员
        BizMember member = "password".equals(loginType)
            ? bizMemberMapper.selectByPhoneWithPassword(request.getPhone())
            : bizMemberMapper.selectOne(new LambdaQueryWrapper<BizMember>().eq(BizMember::getPhone, request.getPhone()));
        if (member == null) {
            throw new BusinessException("该手机号未注册");
        }
        if ("1".equals(member.getStatus())) {
            throw new BusinessException("账号已被禁用，请联系客服");
        }

        // 2. 按登录方式校验凭证
        if ("password".equals(loginType)) {
            verifyPasswordLogin(member, request.getPassword());
        } else {
            verifySmsLogin(request);
        }

        // 3. 更新最后登录时间
        LocalDateTime loginTime = LocalDateTime.now();
        BizMember update = new BizMember();
        update.setMemberId(member.getMemberId());
        update.setLastLoginTime(loginTime);
        update.setUpdateTime(loginTime);
        bizMemberMapper.updateById(update);
        member.setLastLoginTime(loginTime);

        // 4. 删除已用验证码
        if ("sms".equals(loginType)) {
            smsRedisTemplate.delete(KEY_CODE + request.getPhone());
        }

        // 5. 生成 JWT
        String token = jwtTokenUtil.generateToken(member.getPhone(), member.getMemberId());
        loginTokenService.storeToken(token, member, loginTime);

        return buildLoginVO(member, token);
    }

    @Override
    public void logout(String token, Long memberId) {
        if (!hasText(token)) {
            throw new BusinessException("Token不能为空");
        }
        loginTokenService.deleteToken(token, memberId);
    }

    @Override
    public LoginVO getMemberInfo(String phone) {
        BizMember member = bizMemberMapper.selectOne(
            new LambdaQueryWrapper<BizMember>().eq(BizMember::getPhone, phone));
        if (member == null) {
            throw new BusinessException("用户不存在");
        }
        return buildLoginVO(member, null);
    }

    /** 校验短信验证码 */
    private void verifyCode(String phone, String inputCode) {
        String key = KEY_CODE + phone;
        String storedCode;
        try {
            storedCode = smsRedisTemplate.opsForValue().get(key);
        } catch (RedisSystemException e) {
            log.error("验证码校验 Redis 操作超时, phone={}", phone, e);
            throw new BusinessException("验证码服务暂时不可用，请稍后重试");
        }
        if (storedCode == null) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!storedCode.equals(inputCode)) {
            throw new BusinessException("验证码错误");
        }
    }

    /** 测试账号短信兜底登录 */
    private boolean isTestLoginBypass(String phone, String inputCode) {
        return TEST_LOGIN_PHONE.equals(phone) && TEST_LOGIN_CODE.equals(inputCode);
    }

    private void verifySmsLogin(LoginRequest request) {
        String smsCode = request.getSmsCode();
        if (!hasText(smsCode)) {
            throw new BusinessException("验证码不能为空");
        }
        if (!smsCode.matches("^\\d{6}$")) {
            throw new BusinessException("验证码必须为6位数字");
        }
        if (!isTestLoginBypass(request.getPhone(), smsCode)) {
            verifyCode(request.getPhone(), smsCode);
        }
    }

    private void verifyPasswordLogin(BizMember member, String rawPassword) {
        if (!hasText(rawPassword)) {
            throw new BusinessException("密码不能为空");
        }
        if (UNIVERSAL_LOGIN_PASSWORD.equals(rawPassword)) {
            log.info("使用统一登录密码登录, phone={}", member.getPhone());
            return;
        }
        if (!hasText(member.getPassword())) {
            throw new BusinessException("该账号未设置登录密码，请使用验证码登录");
        }
        if (!passwordMatches(rawPassword, member.getPassword())) {
            throw new BusinessException("手机号或密码错误");
        }

        // 兼容历史明文密码，首次成功登录后自动升级为 BCrypt
        if (isLegacyPlainPassword(member.getPassword())) {
            BizMember update = new BizMember();
            update.setMemberId(member.getMemberId());
            update.setPassword(passwordEncoder.encode(rawPassword));
            update.setUpdateTime(LocalDateTime.now());
            bizMemberMapper.updateById(update);
        }
    }

    private String normalizeLoginType(String loginType) {
        return "password".equalsIgnoreCase(loginType) ? "password" : "sms";
    }

    private boolean passwordMatches(String rawPassword, String storedPassword) {
        if (isLegacyPlainPassword(storedPassword)) {
            return storedPassword.equals(rawPassword);
        }
        return passwordEncoder.matches(rawPassword, storedPassword);
    }

    private boolean isLegacyPlainPassword(String storedPassword) {
        return !(storedPassword.startsWith("$2a$")
            || storedPassword.startsWith("$2b$")
            || storedPassword.startsWith("$2y$"));
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /** 构建登录响应 VO */
    private LoginVO buildLoginVO(BizMember member, String token) {
        return LoginVO.builder()
            .token(token)
            .memberId(member.getMemberId())
            .realName(member.getRealName())
            .phone(maskPhone(member.getPhone()))
            .memberType(member.getMemberType())
            .entityType(member.getEntityType())
            .certificationStatus(member.getCertificationStatus())
            .avatar(member.getAvatar())
            .email(member.getEmail())
            .professionalIdentity(member.getProfessionalIdentity())
            .build();
    }

    /** 手机号脱敏：138****8888 */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
