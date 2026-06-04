package com.xl.copyright.portal.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationVO {

    private Long notifyId;
    private String notifyType;
    private String notifySubType;
    private String title;
    private String content;
    private String bizType;
    private Long bizId;
    private String bizExtra;
    private String jumpType;
    private String jumpUrl;
    private String jumpParams;
    private String isRead;
    private LocalDateTime readTime;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
}
