package com.xl.copyright.portal.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ContractApplyRequest {
    /** 关联短剧ID */
    @NotNull(message = "请选择关联短剧")
    private Long dramaId;
    /** 合同类型：exclusive/non_exclusive/buyout/joint */
    @NotBlank(message = "请选择合同类型")
    private String authType;
    /** 授权平台（多选逗号分隔）：1=乙方自有平台、2=乙方端原生平台、3=乙方转授权平台、4=其他 */
    private String authPlatform;
    /** 分成方式 */
    private String remunerationMethod;
    /** 发票类型：1-增值税专用；2-增值税普通 */
    @NotBlank(message = "请选择发票类型")
    private String invoiceType;
    /** 发票税点：3 或 6 */
    @NotNull(message = "请选择发票税点")
    private Integer invoiceTaxRate;
    /** 签约备注 */
    private String remarks;
}
