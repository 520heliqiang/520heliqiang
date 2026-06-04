package com.xl.copyright.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xl.copyright.portal.entity.BizMember;
import com.xl.copyright.portal.mapper.BizMemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security 用户详情服务
 * 从 biz_member 表按手机号加载门户端用户
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final BizMemberMapper bizMemberMapper;

    @Override
    public UserDetails loadUserByUsername(String phone) throws UsernameNotFoundException {
        BizMember member = bizMemberMapper.selectOne(
            new LambdaQueryWrapper<BizMember>().eq(BizMember::getPhone, phone));
        if (member == null) {
            throw new UsernameNotFoundException("用户不存在: " + phone);
        }
        return new LoginUser(member.getMemberId(), member.getPhone(), member.getMemberType());
    }
}
