package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("biz_drama_category_tag")
public class BizDramaCategoryTag implements Serializable {

    @TableId("id")
    private Long id;

    @TableField("pid")
    private Long parentId;

    @TableField("name")
    private String tagName;

    @TableField("sort")
    private Integer sortNo;

    @TableField("is_delete")
    private String delFlag;
}
