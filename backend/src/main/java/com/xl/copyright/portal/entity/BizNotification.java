package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 站内消息通知表
 */
@Data
@TableName("biz_notification")
public class BizNotification implements Serializable {

    @TableId(value = "notify_id", type = IdType.AUTO)
    private Long notifyId;

    private Long memberId;

    /** 接收系统用户ID */
    private Long userId;

    /** 通知类型：audit_result/contract/settlement/system */
    private String notifyType;

    /** 子类型/模板编码 */
    private String notifySubType;

    /** 通知标题 */
    private String title;

    /** 通知内容 */
    private String content;

    /** 关联业务类型 */
    private String bizType;

    /** 关联业务ID */
    private Long bizId;

    /** 扩展业务参数 */
    private String bizExtra;

    /** 跳转类型：none/route/url */
    private String jumpType;

    /** 前端跳转地址或外链 */
    private String jumpUrl;

    /** 跳转参数 */
    private String jumpParams;

    /** 是否已读：0-未读 1-已读 */
    private String isRead;

    /** 阅读时间 */
    private LocalDateTime readTime;

    /** 消息来源：admin/portal/system/job */
    private String sourceSystem;

    /** 消息发布时间 */
    private LocalDateTime publishTime;

    @TableLogic(value = "0", delval = "1")
    private String delFlag;

    private LocalDateTime createTime;

    private String updateBy;

    private LocalDateTime updateTime;
}
