package com.xl.copyright.portal.service.impl;

import com.xl.copyright.common.service.AliyunSmsService;
import com.xl.copyright.portal.dto.LoginRequest;
import com.xl.copyright.portal.entity.BizMember;
import com.xl.copyright.portal.mapper.BizMemberMapper;
import com.xl.copyright.portal.vo.LoginVO;
import com.xl.copyright.security.JwtTokenUtil;
import com.xl.copyright.security.LoginTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private BizMemberMapper bizMemberMapper;

    @Mock
    private JwtTokenUtil jwtTokenUtil;

    @Mock
    private LoginTokenService loginTokenService;

    @Mock
    private AliyunSmsService aliyunSmsService;

    @Mock
    private StringRedisTemplate smsRedisTemplate;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void loginShouldAllowConfiguredTestPhoneWithFallbackCode() {
        LoginRequest request = new LoginRequest();
        request.setPhone("18533203386");
        request.setSmsCode("121730");

        BizMember member = new BizMember();
        member.setMemberId(100L);
        member.setPhone("18533203386");
        member.setRealName("Test User");
        member.setStatus("0");
        member.setMemberType("scriptwriter");
        member.setEntityType("personal");
        member.setCertificationStatus("0");

        when(bizMemberMapper.selectOne(any())).thenReturn(member);
        when(jwtTokenUtil.generateToken("18533203386", 100L)).thenReturn("test-token");

        LoginVO result = authService.login(request);

        assertNotNull(result);
        assertEquals("test-token", result.getToken());
        assertEquals("185****3386", result.getPhone());
        verify(bizMemberMapper).updateById(any(BizMember.class));
        verify(smsRedisTemplate).delete(eq("sms:code:18533203386"));
        verify(loginTokenService).storeToken(eq("test-token"), argThat(savedMember ->
                savedMember != null
                        && Long.valueOf(100L).equals(savedMember.getMemberId())
                        && "Test User".equals(savedMember.getRealName())
                        && "18533203386".equals(savedMember.getPhone())), any());
        verifyNoInteractions(aliyunSmsService);
    }

    @Test
    void logoutShouldDeleteTokenFromRedis() {
        authService.logout("test-token", 100L);

        verify(loginTokenService).deleteToken("test-token", 100L);
    }
}
