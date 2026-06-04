package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 供应商表
 */
@Data
@TableName("biz_vendor")
public class BizVendor implements Serializable {

    @TableId("id")
    private Long id;

    /** 供应商编码 */
    private String vendor;

    /** 供应商名称（企业全称，用于匹配） */
    private String vendorText;
}
