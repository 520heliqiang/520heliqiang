package com.xl.copyright.portal.vo;

import lombok.Data;

import java.util.List;

@Data
public class SettlementDataCenterDetailPageVO {

    private List<SettlementDataCenterDetailVO> records;

    private Long total;
}
