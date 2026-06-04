package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 短剧提审材料
 */
@Data
@TableName("biz_drama_supplement")
public class BizDramaSupplement implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long dramaId;

    /** 成本比例配置表 URL */
    private String costTableUrl;

    /** 权利声明文件 URL */
    private String rightsDeclUrl;

    /** 剧目制作证明材料 URL */
    private String productionProofUrl;

    /** 版权采买&播出授权证明材料 URL */
    private String copyrightProofUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
