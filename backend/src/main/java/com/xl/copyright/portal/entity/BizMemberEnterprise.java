package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 企业信息实体
 */
@Data
@TableName("biz_member_enterprise")
public class BizMemberEnterprise implements Serializable {

    @TableId(value = "enterprise_id", type = IdType.AUTO)
    private Long enterpriseId;

    /** 会员ID */
    private Long memberId;

    /** 企业全称 */
    private String companyName;

    /** 企业类型：llc/sole/partner/self */
    private String companyType;

    /** 统一社会信用代码 */
    private String creditCode;

    /** 联系人姓名 */
    private String contactName;

    /** 联系人职位 */
    @TableField("contact_position")
    private String contactTitle;

    /** 联系电话 */
    private String contactPhone;

    /** 企业邮箱 */
    private String companyEmail;

    /** 注册地址 */
    @TableField("registered_address")
    private String address;

    /** 营业执照URL */
    private String licenseUrl;

    /** 关联供应商编码（匹配 biz_vendor.vendor） */
    private String vendor;

    /** 逻辑删除：0-存在，1-删除 */
    @TableLogic(value = "0", delval = "1")
    private String delFlag;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
