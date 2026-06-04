package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 短剧演员表
 */
@Data
@TableName("biz_drama_actor")
public class BizDramaActor implements Serializable {

    @TableId(value = "actor_id", type = IdType.AUTO)
    private Long actorId;

    private Long dramaId;

    private String actorName;

    /** male / female / other */
    private String gender;

    private String introduction;

    private Integer sortOrder;

    @TableLogic(value = "0", delval = "1")
    private String delFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
