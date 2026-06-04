package com.xl.copyright.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * 门户端登录用户信息（Spring Security UserDetails 实现）
 */
public class LoginUser implements UserDetails {

    private final Long memberId;
    private final String phone;
    private final String memberType;
    private final String realName;
    private final String loginTime;

    public LoginUser(Long memberId, String phone, String memberType) {
        this(memberId, phone, memberType, null, null);
    }

    public LoginUser(Long memberId, String phone, String memberType, String realName, String loginTime) {
        this.memberId = memberId;
        this.phone = phone;
        this.memberType = memberType;
        this.realName = realName;
        this.loginTime = loginTime;
    }

    public Long getMemberId() {
        return memberId;
    }

    public String getMemberType() {
        return memberType;
    }

    public String getRealName() {
        return realName;
    }

    public String getLoginTime() {
        return loginTime;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.emptyList();
    }

    @Override
    public String getPassword() {
        return null;
    }

    /** 用手机号作为用户名（对应 JWT subject） */
    @Override
    public String getUsername() {
        return phone;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
