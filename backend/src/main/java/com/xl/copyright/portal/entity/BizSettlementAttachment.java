package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_settlement_attachment")
public class BizSettlementAttachment {

    @TableId(value = "attachment_id", type = IdType.AUTO)
    private Long attachmentId;

    private Long settlementId;

    private String attachmentType;

    private String fileName;

    private Long fileSize;

    private String fileType;

    private String ossUrl;

    private String feishuFileCode;

    private String feishuResponseJson;

    private String remark;

    @TableLogic(value = "0", delval = "1")
    private String delFlag;

    private String createBy;

    private LocalDateTime createTime;

    private String updateBy;

    private LocalDateTime updateTime;
}
