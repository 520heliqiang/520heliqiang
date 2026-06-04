package com.xl.copyright.portal.mapper;

import com.xl.copyright.portal.vo.SettlementDataCenterItemVO;
import com.xl.copyright.portal.vo.SettlementDataCenterDetailVO;
import com.xl.copyright.portal.vo.SettlementDataCenterMetricRowVO;
import com.xl.copyright.portal.vo.SettlementDataCenterSummaryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BizSettlementChannelMapper {

    List<SettlementDataCenterItemVO> selectProducerSettlementCenterList(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("year") String year,
            @Param("pageSize") int pageSize,
            @Param("offset") int offset);

    Long selectProducerSettlementCenterCount(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("year") String year);

    SettlementDataCenterSummaryVO selectProducerSettlementCenterSummary(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("year") String year);

    List<SettlementDataCenterItemVO> selectScriptwriterSettlementCenterList(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("year") String year,
            @Param("pageSize") int pageSize,
            @Param("offset") int offset);

    Long selectScriptwriterSettlementCenterCount(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("year") String year);

    SettlementDataCenterSummaryVO selectScriptwriterSettlementCenterSummary(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("year") String year);

    List<SettlementDataCenterItemVO> selectProducerSettlementDataCenterPage(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo,
            @Param("pageSize") int pageSize,
            @Param("offset") int offset);

    Long selectProducerSettlementDataCenterCount(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    SettlementDataCenterSummaryVO selectProducerSettlementDataCenterSummary(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    List<SettlementDataCenterDetailVO> selectProducerSettlementDataCenterDailySummary(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    List<SettlementDataCenterMetricRowVO> selectProducerSettlementDataCenterMetricRows(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateTo") Integer dateTo);

    List<SettlementDataCenterDetailVO> selectProducerSettlementDataCenterDetail(
            @Param("memberId") Long memberId,
            @Param("projectId") String projectId,
            @Param("contractId") Long contractId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo,
            @Param("pageSize") int pageSize,
            @Param("offset") int offset);

    Long selectProducerSettlementDataCenterDetailCount(
            @Param("memberId") Long memberId,
            @Param("projectId") String projectId,
            @Param("contractId") Long contractId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    List<SettlementDataCenterItemVO> selectScriptwriterSettlementDataCenterPage(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo,
            @Param("pageSize") int pageSize,
            @Param("offset") int offset);

    Long selectScriptwriterSettlementDataCenterCount(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    SettlementDataCenterSummaryVO selectScriptwriterSettlementDataCenterSummary(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    List<SettlementDataCenterDetailVO> selectScriptwriterSettlementDataCenterDailySummary(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    List<SettlementDataCenterMetricRowVO> selectScriptwriterSettlementDataCenterMetricRows(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateTo") Integer dateTo);

    List<SettlementDataCenterDetailVO> selectScriptwriterSettlementDataCenterDetail(
            @Param("memberId") Long memberId,
            @Param("projectId") String projectId,
            @Param("contractId") Long contractId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo,
            @Param("pageSize") int pageSize,
            @Param("offset") int offset);

    Long selectScriptwriterSettlementDataCenterDetailCount(
            @Param("memberId") Long memberId,
            @Param("projectId") String projectId,
            @Param("contractId") Long contractId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);
}
