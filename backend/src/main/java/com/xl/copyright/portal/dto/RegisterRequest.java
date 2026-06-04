package com.xl.copyright.portal.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 注册请求 DTO
 */
@Data
public class RegisterRequest {

    /** 手机号 */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 区号，默认 +86 */
    private String areaCode = "+86";

    /** 短信验证码 */
    @NotBlank(message = "验证码不能为空")
    @Pattern(regexp = "^\\d{6}$", message = "验证码必须为6位数字")
    private String smsCode;

    /** 真实姓名 */
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    /** 注册类型：scriptwriter-剧本方，producer-制作方 */
    @NotBlank(message = "注册类型不能为空")
    private String memberType;

    /** 主体类型：personal-个人，enterprise-企业 */
    @NotBlank(message = "主体类型不能为空")
    private String entityType;

    /** 电子邮箱（选填） */
    private String email;

    /** 创作身份（剧本方选填）：独立编剧/编剧团队负责人/影视专业在校生/跨界创作者 */
    private String professionalIdentity;

    /** 从业年限（选填）：1年以下/1-3年/3-8年/8年以上 */
    private String yearsInIndustry;

    /** 个人简介（选填） */
    private String bio;
}
