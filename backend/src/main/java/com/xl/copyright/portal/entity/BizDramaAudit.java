package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 短剧审核记录
 */
@Data
@TableName("biz_drama_audit")
public class BizDramaAudit implements Serializable {

    @TableId(value = "audit_id", type = IdType.AUTO)
    private Long auditId;

    private Long dramaId;

    /** 审核结果：approved/rejected */
    private String auditResult;

    /** 审核意见 */
    private String auditOpinion;

    private String auditor;

    private LocalDateTime auditTime;

    private LocalDateTime createTime;
}
