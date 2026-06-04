package com.xl.copyright.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xl.copyright.portal.entity.BizContract;
import com.xl.copyright.portal.vo.ContractDetailVO;
import com.xl.copyright.portal.vo.ContractListItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BizContractMapper extends BaseMapper<BizContract> {

    List<ContractListItemVO> selectContractListPaged(
            @Param("memberId") Long memberId,
            @Param("memberType") String memberType,
            @Param("keyword") String keyword,
            @Param("contractStatus") String contractStatus,
            @Param("pageSize") long pageSize,
            @Param("offset") long offset);

    Long selectContractListCount(
            @Param("memberId") Long memberId,
            @Param("memberType") String memberType,
            @Param("keyword") String keyword,
            @Param("contractStatus") String contractStatus);

    ContractDetailVO selectContractDetail(@Param("contractId") Long contractId,
                                          @Param("memberType") String memberType);
}
