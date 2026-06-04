package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("biz_script_submission_file")
public class BizScriptSubmissionFile implements Serializable {

    @TableId(value = "file_id", type = IdType.AUTO)
    private Long fileId;

    private Long scriptId;

    private Integer fileType;

    private Integer attachmentType;

    private Integer versionNo;

    private Integer isCurrent;

    private String displayName;

    private String fileName;

    private String fileUrl;

    private String fileExt;

    private Long fileSize;

    private Integer pageCount;

    private Integer uploadStatus;

    private Integer uploadProgress;

    private Integer sortNo;

    private String remark;

    private String aiRequestId;

    private Integer aiReviewStatus;

    private String aiReviewMessage;

    private String aiReviewResult;

    private LocalDateTime aiSubmitTime;

    private LocalDateTime aiLastQueryTime;

    private LocalDateTime aiResultTime;

    @TableLogic(value = "0", delval = "1")
    private String delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private String createBy;

    private String updateBy;
}
