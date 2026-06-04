package com.xl.copyright.portal.controller;

import com.xl.copyright.common.result.Result;
import com.xl.copyright.portal.dto.LoginRequest;
import com.xl.copyright.portal.dto.RegisterRequest;
import com.xl.copyright.portal.dto.SmsCodeRequest;
import com.xl.copyright.portal.service.AuthService;
import com.xl.copyright.portal.vo.LoginVO;
import com.xl.copyright.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import static com.xl.copyright.common.constants.Constants.TOKEN_HEADER;
import static com.xl.copyright.common.constants.Constants.TOKEN_PREFIX;

/**
 * 门户端认证接口
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 发送短信验证码
     */
    @PostMapping("/sms/send")
    public Result<String> sendSmsCode(@Valid @RequestBody SmsCodeRequest request,
                                      HttpServletRequest httpRequest) {
        String clientIp = resolveClientIp(httpRequest);
        authService.sendSmsCode(request, clientIp);
        return Result.success("验证码已发送，请查收短信");
    }

    /** 提取真实客户端 IP（兼容反向代理） */
    private String resolveClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (isBlank(ip)) ip = request.getHeader("X-Real-IP");
        if (isBlank(ip)) ip = request.getHeader("Proxy-Client-IP");
        if (isBlank(ip)) ip = request.getRemoteAddr();
        // X-Forwarded-For 可能包含多个 IP，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private boolean isBlank(String s) {
        return s == null || s.isEmpty() || "unknown".equalsIgnoreCase(s);
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(authService.register(request));
    }

    /**
     * 登录（手机号 + 短信验证码）
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    /**
     * 退出登录（需携带 Token）
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request,
                               @AuthenticationPrincipal LoginUser loginUser) {
        String authHeader = request.getHeader(TOKEN_HEADER);
        if (authHeader == null || !authHeader.startsWith(TOKEN_PREFIX)) {
            return Result.error(401, "未登录");
        }
        authService.logout(authHeader.substring(TOKEN_PREFIX.length()),
                loginUser == null ? null : loginUser.getMemberId());
        return Result.success();
    }

    /**
     * 获取当前登录用户信息（需携带 Token）
     */
    @GetMapping("/me")
    public Result<LoginVO> me(@AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error(401, "未登录");
        }
        return Result.success(authService.getMemberInfo(loginUser.getUsername()));
    }
}
