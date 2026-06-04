package com.xl.copyright.portal.service;

import com.xl.copyright.portal.dto.LoginRequest;
import com.xl.copyright.portal.dto.RegisterRequest;
import com.xl.copyright.portal.dto.SmsCodeRequest;
import com.xl.copyright.portal.vo.LoginVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 发送短信验证码
     * @param request  请求参数
     * @param clientIp 客户端 IP，用于防刷限制
     */
    void sendSmsCode(SmsCodeRequest request, String clientIp);

    /**
     * 注册
     */
    LoginVO register(RegisterRequest request);

    /**
     * 登录（短信验证码 / 密码）
     */
    LoginVO login(LoginRequest request);

    /**
     * 退出登录
     */
    void logout(String token, Long memberId);

    /**
     * 根据手机号获取会员信息（用于 /auth/me）
     */
    LoginVO getMemberInfo(String phone);
}
