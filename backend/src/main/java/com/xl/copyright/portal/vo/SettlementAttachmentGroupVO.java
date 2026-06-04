package com.xl.copyright.portal.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SettlementAttachmentGroupVO {

    private List<SettlementAttachmentVO> receiptFiles = new ArrayList<>();

    private List<SettlementAttachmentVO> documentFiles = new ArrayList<>();
}
