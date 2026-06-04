package com.xl.copyright.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xl.copyright.portal.entity.BizSettlement;
import com.xl.copyright.portal.vo.SettlementBillDetailVO;
import com.xl.copyright.portal.vo.SettlementListItemVO;
import com.xl.copyright.portal.vo.SettlementWorkPeriodVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface BizSettlementMapper extends BaseMapper<BizSettlement> {

    BigDecimal sumNetAmountByMemberId(@Param("memberId") Long memberId);

    List<SettlementListItemVO> selectSettlementList(@Param("memberId") Long memberId);

    Long countOwnedSettlement(@Param("memberId") Long memberId,
                              @Param("settlementId") Long settlementId);

    String selectSettlementStatus(@Param("memberId") Long memberId,
                                  @Param("settlementId") Long settlementId);

    List<SettlementWorkPeriodVO> selectSettlementWorkPeriods(@Param("memberId") Long memberId,
                                                             @Param("projectId") String projectId,
                                                             @Param("contractId") Long contractId,
                                                             @Param("contractType") String contractType);

    SettlementBillDetailVO selectSettlementBillDetail(@Param("memberId") Long memberId,
                                                      @Param("settlementId") Long settlementId);

}
