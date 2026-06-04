package com.xl.copyright.portal.mapper;

import com.xl.copyright.portal.vo.DashboardPlatformIncomeVO;
import com.xl.copyright.portal.vo.SettlementDataCenterDetailVO;
import com.xl.copyright.portal.vo.SettlementDataDayVO;
import com.xl.copyright.portal.vo.SettlementDataDetailVO;
import com.xl.copyright.portal.vo.SettlementTemplateMetricVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface IncomeMapper {

    /** 工作台：平台收益汇总 */
    DashboardPlatformIncomeVO selectPlatformIncome(
            @Param("memberId") Long memberId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    /** 数据中心：按日汇总（active合同，分页） */
    List<SettlementDataDayVO> selectSettlementDataByDay(
            @Param("memberId") Long memberId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo,
            @Param("pageSize") int pageSize,
            @Param("offset") int offset);

    /** 数据中心：按日汇总总条数 */
    Long selectSettlementDataCount(
            @Param("memberId") Long memberId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    /** 数据中心：按月汇总流水（不含红果） */
    List<Map<String, Object>> selectSettlementDataMonthSums(
            @Param("memberId") Long memberId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    /** 数据中心：每月最新结算日（用于红果叠加） */
    List<Map<String, Object>> selectLatestStatDatePerMonth(
            @Param("memberId") Long memberId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    /** 数据中心：按项目按日汇总（基于 content_revenue_overview） */
    List<SettlementDataDayVO> selectSettlementProjectDataByDay(
            @Param("projectIds") List<String> projectIds,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    /** 数据中心：按日短剧明细（active合同） */
    List<SettlementDataDetailVO> selectSettlementDataDetail(
            @Param("memberId") Long memberId,
            @Param("statDate") Integer statDate);

    /** 数据中心：按项目查收益明细（基于 content_revenue_overview） */
    List<SettlementDataDetailVO> selectSettlementProjectDataDetail(
            @Param("projectIds") List<String> projectIds,
            @Param("statDate") Integer statDate);

    /** movie_id → video_project_id 映射（active合同） */
    List<Map<String, Object>> selectMovieToProjectMap(@Param("memberId") Long memberId);

    /** video_project_id → 项目名称 映射（active合同） */
    List<Map<String, Object>> selectProjectNames(@Param("memberId") Long memberId);

    /** 红果收入汇总（工作台，所有短剧） */
    BigDecimal selectHongguoTotal(@Param("memberId") Long memberId);

    /** 红果收入按项目（active合同） */
    List<Map<String, Object>> selectHongguoByProject(@Param("memberId") Long memberId);

    /** 红果收入按项目指定月份（active合同） */
    List<Map<String, Object>> selectHongguoByProjectForMonth(
            @Param("memberId") Long memberId,
            @Param("month") String month);

    /** 红果收入按月汇总（数据中心，active合同且有movie映射） */
    List<Map<String, Object>> selectHongguoByMonth(@Param("memberId") Long memberId);

    /** 制作方：结算数据中心按日汇总 */
    List<SettlementDataCenterDetailVO> selectProducerSettlementDataCenterDailySummary(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    /** 制作方：结算数据中心项目按日明细 */
    List<SettlementDataCenterDetailVO> selectProducerSettlementDataCenterDetail(
            @Param("memberId") Long memberId,
            @Param("projectId") String projectId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo,
            @Param("pageSize") int pageSize,
            @Param("offset") int offset);

    Long selectProducerSettlementDataCenterDetailCount(
            @Param("memberId") Long memberId,
            @Param("projectId") String projectId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    /** 剧本方：结算数据中心按日汇总 */
    List<SettlementDataCenterDetailVO> selectScriptwriterSettlementDataCenterDailySummary(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    /** 剧本方：结算数据中心项目按日明细 */
    List<SettlementDataCenterDetailVO> selectScriptwriterSettlementDataCenterDetail(
            @Param("memberId") Long memberId,
            @Param("projectId") String projectId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo,
            @Param("pageSize") int pageSize,
            @Param("offset") int offset);

    Long selectScriptwriterSettlementDataCenterDetailCount(
            @Param("memberId") Long memberId,
            @Param("projectId") String projectId,
            @Param("dateFrom") Integer dateFrom,
            @Param("dateTo") Integer dateTo);

    SettlementTemplateMetricVO selectSettlementTemplateMetric(
            @Param("memberId") Long memberId,
            @Param("contractId") Long contractId,
            @Param("projectId") String projectId,
            @Param("contractType") String contractType,
            @Param("settlementPeriod") String settlementPeriod);
}
