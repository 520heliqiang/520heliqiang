package com.xl.copyright.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Redis 中缓存的登录会话
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginTokenCache {

    private String token;

    private Long memberId;

    private String realName;

    private String phone;

    private String memberType;

    private String loginTime;
}
