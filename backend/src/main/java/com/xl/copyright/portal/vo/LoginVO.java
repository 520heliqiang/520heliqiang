package com.xl.copyright.portal.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 登录/注册成功响应
 */
@Data
@Builder
public class LoginVO {

    /** JWT Token */
    private String token;

    /** 会员ID */
    private Long memberId;

    /** 真实姓名 */
    private String realName;

    /** 手机号（脱敏） */
    private String phone;

    /** 注册类型：scriptwriter-剧本方，producer-制作方 */
    private String memberType;

    /** 主体类型：personal-个人，enterprise-企业 */
    private String entityType;

    /** 认证状态：0-未认证，1-已认证 */
    private String certificationStatus;

    /** 头像地址 */
    private String avatar;

    /** 邮箱 */
    private String email;

    /** 创作身份 */
    private String professionalIdentity;
}
