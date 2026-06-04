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
@TableName("biz_script_submission")
public class BizScriptSubmission implements Serializable {

    @TableId(value = "script_id", type = IdType.AUTO)
    private Long scriptId;

    private String videoProjectId;

    private Long contractId;

    private Integer authNature;

    private Integer subLicenseRight;

    private Integer rightsProtection;

    private String scriptCode;

    private Long memberId;

    private String scriptName;

    private Integer submissionLength;

    private Integer workType;

    private Integer scriptType;

    private Integer authMode;

    private String authType;

    private Integer scriptWordCount;

    private String scriptIntro;

    private String authorName;

    private String authorPenName;

    private String authorIdNumber;

    private Integer totalEpisodes;

    private Integer genderTarget;

    private Integer themeType;

    private Integer submitStatus;

    private String auditOpinion;

    private String rejectDetails;

    private String signStatus;

    private Integer latestMainVersion;

    private Long latestMainFileId;

    private String remark;

    @TableLogic(value = "0", delval = "1")
    private String delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private String createBy;

    private String updateBy;
}
