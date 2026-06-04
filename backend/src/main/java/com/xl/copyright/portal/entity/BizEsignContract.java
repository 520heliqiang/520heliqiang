package com.xl.copyright.portal.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * e签宝签署记录（由管理后台写入，门户端只读）
 */
@Data
@TableName("biz_esign_contract")
public class BizEsignContract implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 关联合同ID */
    private Long bizContractId;

    /** e签宝签署流程ID */
    private String esignFlowId;

    /** 管理后台生成的签署链接 */
    private String signUrl;

    /** 合同预览文件URL */
    private String previewFileUrl;

    /** 已签署合同下载URL */
    private String downloadUrl;

    /** 流程状态：COMPLETE / CANCELLED / REJECTED / EXPIRED */
    private String flowStatus;

    /** 签署状态：SIGNED / PARTIAL_SIGNED */
    private String signStatus;
}
