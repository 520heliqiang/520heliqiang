package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 门户端会员实体
 */
@Data
@TableName("biz_member")
public class BizMember implements Serializable {

    @TableId(value = "member_id", type = IdType.AUTO)
    private Long memberId;

    /** 真实姓名 */
    private String realName;

    /** 手机号码（唯一，作为登录账号） */
    private String phone;

    /** 区号，默认 +86 */
    private String areaCode;

    /** 电子邮箱 */
    private String email;

    /** 身份证号 */
    private String idNumber;

    /** 注册类型：scriptwriter-剧本方，producer-制作方 */
    private String memberType;

    /** 主体类型：personal-个人，enterprise-企业 */
    private String entityType;

    /** 常用地址 */
    private String address;

    /** 创作身份：独立编剧/编剧团队负责人/影视专业在校生/跨界创作者 */
    private String professionalIdentity;

    /** 从业年限：1年以下/1-3年/3-8年/8年以上 */
    private String yearsInIndustry;

    /** 个人简介 */
    private String bio;

    /** 头像地址 */
    private String avatar;

    /** 登录密码（短信验证码登录时可为空） */
    @TableField(select = false)
    private String password;

    /** 认证状态：0-未认证，1-已认证 */
    private String certificationStatus;

    /** 状态：0-正常，1-禁用 */
    private String status;

    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;

    /** 逻辑删除：0-存在，1-删除 */
    @TableLogic(value = "0", delval = "1")
    private String delFlag;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新者 */
    private String updateBy;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 备注 */
    private String remark;
}
