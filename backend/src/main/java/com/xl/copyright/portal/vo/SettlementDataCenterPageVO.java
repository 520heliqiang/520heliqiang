package com.xl.copyright.portal.vo;

import lombok.Data;

import java.util.List;

@Data
public class SettlementDataCenterPageVO {

    private List<SettlementDataCenterItemVO> records;

    private Long total;

    private SettlementDataCenterSummaryVO summary;
}
