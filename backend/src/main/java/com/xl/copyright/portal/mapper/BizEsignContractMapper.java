package com.xl.copyright.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xl.copyright.portal.entity.BizEsignContract;
import org.apache.ibatis.annotations.Mapper;

/**
 * e签宝签署记录 Mapper（只读）
 */
@Mapper
public interface BizEsignContractMapper extends BaseMapper<BizEsignContract> {

    BizEsignContract findByContractId(Long contractId);

    BizEsignContract findByFlowId(String flowId);
}
