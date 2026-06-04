package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("biz_member_payment")
public class BizMemberPayment implements Serializable {

    @TableId(value = "payment_id", type = IdType.AUTO)
    private Long paymentId;

    private Long memberId;

    /** 主体类型：personal-个人 / enterprise-企业 */
    private String entityType;

    /** 收款方式：bank / alipay / wechat */
    private String accountType;

    /** 开户银行 */
    private String bankName;

    /** 开户支行 */
    private String branchName;

    /** 账户名 / 真实姓名 */
    private String accountName;

    /** 账号（银行卡号 / 支付宝账号 / 微信号） */
    private String accountNumber;

    /** 纳税人类型 */
    private String taxpayerType;

    /** 发票类型 */
    private String invoiceType;

    /** 验证状态：0-未验证，1-已验证 */
    private String verifyStatus;

    @TableField(value = "is_default")
    private String defaultFlag;

    @TableLogic(value = "0", delval = "1")
    private String delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
