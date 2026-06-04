package com.xl.copyright.portal.service;

import com.xl.copyright.portal.mapper.BizSettlementChannelMapper;
import com.xl.copyright.portal.mapper.IncomeMapper;
import com.xl.copyright.portal.vo.DashboardPlatformIncomeVO;
import com.xl.copyright.portal.vo.SettlementDataCenterDetailVO;
import com.xl.copyright.portal.vo.SettlementDataCenterMetricRowVO;
import com.xl.copyright.portal.vo.SettlementDataCenterDetailPageVO;
import com.xl.copyright.portal.vo.SettlementDataCenterPageVO;
import com.xl.copyright.portal.vo.SettlementDataCenterSummaryVO;
import com.xl.copyright.portal.vo.SettlementDataDayVO;
import com.xl.copyright.portal.vo.SettlementDataDetailVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class IncomeQueryService {

    private final BizSettlementChannelMapper bizSettlementChannelMapper;
    private final IncomeMapper incomeMapper;

    public IncomeQueryService(BizSettlementChannelMapper bizSettlementChannelMapper,
                              IncomeMapper incomeMapper) {
        this.bizSettlementChannelMapper = bizSettlementChannelMapper;
        this.incomeMapper = incomeMapper;
    }

    public SettlementDataCenterPageVO getProducerSettlementDataCenterPage(Long memberId,
                                                                          String keyword,
                                                                          Integer dateFrom,
                                                                          Integer dateTo,
                                                                          int page,
                                                                          int pageSize) {
        int offset = (page - 1) * pageSize;
        List<com.xl.copyright.portal.vo.SettlementDataCenterItemVO> records =
                bizSettlementChannelMapper.selectProducerSettlementDataCenterPage(memberId, keyword, dateFrom, dateTo, pageSize, offset);
        Long total = bizSettlementChannelMapper.selectProducerSettlementDataCenterCount(memberId, keyword, dateFrom, dateTo);
        List<SettlementDataCenterMetricRowVO> metricRows =
                bizSettlementChannelMapper.selectProducerSettlementDataCenterMetricRows(memberId, keyword, dateTo);
        return buildSettlementDataCenterPage(records, total, metricRows, dateFrom, dateTo);
    }

    public SettlementDataCenterDetailPageVO getProducerSettlementDataCenterDetail(Long memberId,
                                                                                  String projectId,
                                                                                  Long contractId,
                                                                                  Integer dateFrom,
                                                                                  Integer dateTo,
                                                                                  int page,
                                                                                  int pageSize) {
        int offset = (page - 1) * pageSize;
        SettlementDataCenterDetailPageVO result = new SettlementDataCenterDetailPageVO();
        result.setRecords(bizSettlementChannelMapper.selectProducerSettlementDataCenterDetail(
                memberId, projectId, contractId, dateFrom, dateTo, pageSize, offset));
        result.setTotal(bizSettlementChannelMapper.selectProducerSettlementDataCenterDetailCount(
                memberId, projectId, contractId, dateFrom, dateTo));
        return result;
    }

    public SettlementDataCenterPageVO getScriptwriterSettlementDataCenterPage(Long memberId,
                                                                              String keyword,
                                                                              Integer dateFrom,
                                                                              Integer dateTo,
                                                                              int page,
                                                                              int pageSize) {
        int offset = (page - 1) * pageSize;
        List<com.xl.copyright.portal.vo.SettlementDataCenterItemVO> records =
                bizSettlementChannelMapper.selectScriptwriterSettlementDataCenterPage(memberId, keyword, dateFrom, dateTo, pageSize, offset);
        Long total = bizSettlementChannelMapper.selectScriptwriterSettlementDataCenterCount(memberId, keyword, dateFrom, dateTo);
        List<SettlementDataCenterMetricRowVO> metricRows =
                bizSettlementChannelMapper.selectScriptwriterSettlementDataCenterMetricRows(memberId, keyword, dateTo);
        return buildSettlementDataCenterPage(records, total, metricRows, dateFrom, dateTo);
    }

    public SettlementDataCenterDetailPageVO getScriptwriterSettlementDataCenterDetail(Long memberId,
                                                                                      String projectId,
                                                                                      Long contractId,
                                                                                      Integer dateFrom,
                                                                                      Integer dateTo,
                                                                                      int page,
                                                                                      int pageSize) {
        int offset = (page - 1) * pageSize;
        SettlementDataCenterDetailPageVO result = new SettlementDataCenterDetailPageVO();
        result.setRecords(bizSettlementChannelMapper.selectScriptwriterSettlementDataCenterDetail(
                memberId, projectId, contractId, dateFrom, dateTo, pageSize, offset));
        result.setTotal(bizSettlementChannelMapper.selectScriptwriterSettlementDataCenterDetailCount(
                memberId, projectId, contractId, dateFrom, dateTo));
        return result;
    }

    // ── 工作台：平台收益汇总 ───────────────────────────────────────────────────
    public DashboardPlatformIncomeVO getDashboardSettlementDataCenterIncome(Long memberId, String memberType) {
        SettlementDataCenterSummaryVO summary = "scriptwriter".equals(memberType)
                ? bizSettlementChannelMapper.selectScriptwriterSettlementDataCenterSummary(memberId, null, null, null)
                : bizSettlementChannelMapper.selectProducerSettlementDataCenterSummary(memberId, null, null, null);
        DashboardPlatformIncomeVO vo = new DashboardPlatformIncomeVO();
        if (summary == null) {
            return vo;
        }
        vo.setMiniProgramShareTotal(bd(summary.getMiniProgramShareTotal()));
        vo.setNativeShareTotal(bd(summary.getNativeShareTotal()));
        vo.setPddShareTotal(bd(summary.getPddShareTotal()));
        vo.setTotalShareTotal(bd(summary.getTotalShareTotal()));
        return vo;
    }

    public DashboardPlatformIncomeVO getDashboardPlatformIncome(Long memberId,
                                                                Integer dateFrom,
                                                                Integer dateTo) {
        DashboardPlatformIncomeVO vo = incomeMapper.selectPlatformIncome(memberId, dateFrom, dateTo);
        if (vo == null) vo = new DashboardPlatformIncomeVO();
        BigDecimal hongguo = incomeMapper.selectHongguoTotal(memberId);
        vo.setContentDistributionIncome(vo.getContentDistributionIncome().add(bd(hongguo)));
        return vo;
    }

    // ── 数据中心：红果收入按月汇总（key=YYYY-MM, value=当月合计）────────────────
    public Map<String, BigDecimal> getHongguoByMonthForDataCenter(Long memberId) {
        List<Map<String, Object>> list = incomeMapper.selectHongguoByMonth(memberId);
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (Map<String, Object> item : list) {
            result.put((String) item.get("dt"), bd((BigDecimal) item.get("hongguo")));
        }
        return result;
    }

    // ── 数据中心：按日汇总（后端分页） ───────────────────────────────────────
    public Map<String, Object> getSettlementDataPage(Long memberId,
                                                      Integer dateFrom,
                                                      Integer dateTo,
                                                      int page,
                                                      int pageSize) {
        int offset = (page - 1) * pageSize;

        // 当前页记录
        List<SettlementDataDayVO> records = incomeMapper.selectSettlementDataByDay(memberId, dateFrom, dateTo, pageSize, offset);
        // 总条数
        Long total = incomeMapper.selectSettlementDataCount(memberId, dateFrom, dateTo);
        // 按月汇总（不含红果）
        List<Map<String, Object>> monthSumList = incomeMapper.selectSettlementDataMonthSums(memberId, dateFrom, dateTo);
        // 每月最新结算日（用于红果叠加）
        List<Map<String, Object>> latestPerMonth = incomeMapper.selectLatestStatDatePerMonth(memberId, dateFrom, dateTo);
        // 红果按月数据
        Map<String, BigDecimal> hongguoByMonth = getHongguoByMonthForDataCenter(memberId);

        // 构建：月份 → 最新 stat_date（整数）
        Map<String, Integer> monthToLatestStatDate = new HashMap<>();
        for (Map<String, Object> item : latestPerMonth) {
            String month = (String) item.get("month");
            Object raw = item.get("latest_stat_date");
            if (month != null && raw != null) {
                monthToLatestStatDate.put(month, ((Number) raw).intValue());
            }
        }

        // 构建：整数 stat_date → 红果金额（该月有红果且该日是最新日才有值）
        Map<Integer, BigDecimal> dateToHongguo = new HashMap<>();
        for (Map.Entry<String, Integer> entry : monthToLatestStatDate.entrySet()) {
            String month = entry.getKey();
            Integer latestStatDate = entry.getValue();
            BigDecimal hg = hongguoByMonth.getOrDefault(month, BigDecimal.ZERO);
            if (hg.compareTo(BigDecimal.ZERO) > 0) {
                dateToHongguo.put(latestStatDate, hg);
            }
        }

        // 将红果叠加到当前页记录
        mergeHongguo(records, dateToHongguo);

        // KPI Top3（始终取最新3条；page=1且pageSize>=3时直接复用）
        List<SettlementDataDayVO> top3;
        if (page == 1 && pageSize >= 3) {
            top3 = records.size() > 3 ? records.subList(0, 3) : new ArrayList<>(records);
        } else {
            top3 = incomeMapper.selectSettlementDataByDay(memberId, dateFrom, dateTo, 3, 0);
            mergeHongguo(top3, dateToHongguo);
        }

        // 按月汇总（含红果）
        Map<String, BigDecimal> monthSums = new LinkedHashMap<>();
        BigDecimal totalShareAmount = BigDecimal.ZERO;
        for (Map<String, Object> item : monthSumList) {
            String month = (String) item.get("month");
            BigDecimal sum = bd((BigDecimal) item.get("share_amount"));
            BigDecimal hg = hongguoByMonth.getOrDefault(month, BigDecimal.ZERO);
            BigDecimal merged = sum.add(hg);
            monthSums.put(month, merged);
            totalShareAmount = totalShareAmount.add(merged);
        }
        // 补充：只有红果、无日结记录的月份
        for (Map.Entry<String, BigDecimal> hgEntry : hongguoByMonth.entrySet()) {
            String month = hgEntry.getKey();
            if (!monthSums.containsKey(month) && hgEntry.getValue().compareTo(BigDecimal.ZERO) > 0) {
                monthSums.put(month, hgEntry.getValue());
                totalShareAmount = totalShareAmount.add(hgEntry.getValue());
            }
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("top3", top3);
        summary.put("totalShareAmount", totalShareAmount);
        summary.put("totalCount", total);
        summary.put("monthSums", monthSums);

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("summary", summary);
        result.put("hongguoByMonth", hongguoByMonth);
        return result;
    }

    // ── 数据中心：按日的短剧明细 ──────────────────────────────────────────────
    public List<SettlementDataDetailVO> getSettlementDataDetailRows(Long memberId, Integer statDate, boolean includeHongguo) {
        Map<String, String> movieToProject = loadMovieToProjectMap(memberId);
        if (movieToProject.isEmpty()) return Collections.emptyList();

        Map<String, String> projectNames = loadProjectNames(memberId);
        Map<String, BigDecimal> hongguoMap = includeHongguo
                ? loadHongguoByProjectForMonth(memberId, statDateToMonth(statDate))
                : Collections.emptyMap();

        List<SettlementDataDetailVO> rows = incomeMapper.selectSettlementDataDetail(memberId, statDate);

        Map<String, BigDecimal[]> projectAgg = new LinkedHashMap<>();
        for (SettlementDataDetailVO row : rows) {
            String movieId = row.getDramaId();
            String projectId = movieToProject.getOrDefault(movieId, movieId);
            BigDecimal[] agg = projectAgg.computeIfAbsent(projectId, k -> new BigDecimal[4]);
            for (int i = 0; i < 4; i++) {
                if (agg[i] == null) agg[i] = BigDecimal.ZERO;
            }
            agg[0] = agg[0].add(bd(row.getFreeIncome()));
            agg[1] = agg[1].add(bd(row.getPaidIncome()));
            agg[2] = agg[2].add(bd(row.getDistributionIncome()));
            agg[3] = agg[3].add(bd(row.getShareAmount()));
        }

        List<SettlementDataDetailVO> result = new ArrayList<>();
        for (Map.Entry<String, BigDecimal[]> entry : projectAgg.entrySet()) {
            String projectId = entry.getKey();
            BigDecimal[] agg = entry.getValue();
            BigDecimal freeIncome = agg[0];
            BigDecimal paidIncome = agg[1];
            BigDecimal pddIncome = agg[2];
            BigDecimal hongguo = hongguoMap.getOrDefault(projectId, BigDecimal.ZERO);
            BigDecimal distIncome = pddIncome.add(hongguo);
            BigDecimal shareAmount = freeIncome.add(paidIncome).add(distIncome);

            SettlementDataDetailVO vo = new SettlementDataDetailVO();
            vo.setDramaId(projectId);
            vo.setDramaTitle(projectNames.getOrDefault(projectId, "其他"));
            vo.setFreeIncome(freeIncome);
            vo.setPaidIncome(paidIncome);
            vo.setDistributionIncome(distIncome);
            vo.setShareAmount(shareAmount);
            result.add(vo);
        }

        // 补充：有红果但当天无日结数据的项目
        for (Map.Entry<String, BigDecimal> hgEntry : hongguoMap.entrySet()) {
            String projectId = hgEntry.getKey();
            if (projectAgg.containsKey(projectId)) continue;
            if (!projectNames.containsKey(projectId)) continue;
            BigDecimal hongguo = hgEntry.getValue();
            if (hongguo.compareTo(BigDecimal.ZERO) <= 0) continue;
            SettlementDataDetailVO vo = new SettlementDataDetailVO();
            vo.setDramaId(projectId);
            vo.setDramaTitle(projectNames.getOrDefault(projectId, "其他"));
            vo.setFreeIncome(BigDecimal.ZERO);
            vo.setPaidIncome(BigDecimal.ZERO);
            vo.setDistributionIncome(hongguo);
            vo.setShareAmount(hongguo);
            result.add(vo);
        }

        result.sort(Comparator.comparing(SettlementDataDetailVO::getDramaTitle,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }

    // ── 私有辅助方法 ──────────────────────────────────────────────────────────

    private Map<String, String> loadMovieToProjectMap(Long memberId) {
        List<Map<String, Object>> list = incomeMapper.selectMovieToProjectMap(memberId);
        Map<String, String> map = new HashMap<>();
        for (Map<String, Object> row : list) {
            String movieId = (String) row.get("moive_id");
            String projectId = String.valueOf(row.get("video_project_id"));
            if (movieId != null) map.put(movieId, projectId);
        }
        return map;
    }

    private Map<String, String> loadProjectNames(Long memberId) {
        List<Map<String, Object>> list = incomeMapper.selectProjectNames(memberId);
        Map<String, String> map = new HashMap<>();
        for (Map<String, Object> row : list) {
            String projectId = String.valueOf(row.get("video_project_id"));
            String name = (String) row.get("video_project_name");
            if (row.get("video_project_id") != null) map.put(projectId, name);
        }
        return map;
    }

    private Map<String, BigDecimal> loadHongguoByProjectForMonth(Long memberId, String month) {
        List<Map<String, Object>> list = incomeMapper.selectHongguoByProjectForMonth(memberId, month);
        Map<String, BigDecimal> map = new HashMap<>();
        for (Map<String, Object> item : list) {
            String projectId = String.valueOf(item.get("video_project_id"));
            map.put(projectId, bd((BigDecimal) item.get("hongguo")));
        }
        return map;
    }

    /** statDate(如 20260228) → YYYY-MM(如 "2026-02") */
    private String statDateToMonth(Integer statDate) {
        String s = String.valueOf(statDate);
        return s.substring(0, 4) + "-" + s.substring(4, 6);
    }

    private BigDecimal bd(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private void mergeHongguo(List<SettlementDataDayVO> rows, Map<Integer, BigDecimal> dateToHongguo) {
        DateTimeFormatter fmt = DateTimeFormatter.BASIC_ISO_DATE;
        for (SettlementDataDayVO row : rows) {
            LocalDate date = row.getStatDate();
            if (date == null) continue;
            int statDateInt = Integer.parseInt(date.format(fmt));
            BigDecimal hg = dateToHongguo.get(statDateInt);
            if (hg != null) {
                row.setHongguoAmount(hg);
                row.setDistributionIncome(bd(row.getDistributionIncome()).add(hg));
                row.setShareAmount(bd(row.getShareAmount()).add(hg));
            }
        }
    }

    private SettlementDataCenterPageVO buildSettlementDataCenterPage(List<com.xl.copyright.portal.vo.SettlementDataCenterItemVO> records,
                                                                     Long total,
                                                                     List<SettlementDataCenterMetricRowVO> metricRows,
                                                                     Integer dateFrom,
                                                                     Integer dateTo) {
        SettlementDataCenterPageVO page = new SettlementDataCenterPageVO();
        page.setRecords(records == null ? Collections.emptyList() : records);
        page.setTotal(total == null ? 0L : total);
        SettlementDataCenterSummaryVO summary = buildSettlementDataCenterSummary(metricRows, dateFrom, dateTo, page.getTotal());
        summary.setTotalCount(page.getTotal());
        page.setSummary(summary);
        return page;
    }

    private SettlementDataCenterSummaryVO buildSettlementDataCenterSummary(List<SettlementDataCenterMetricRowVO> metricRows,
                                                                           Integer dateFrom,
                                                                           Integer dateTo,
                                                                           Long totalCount) {
        SettlementDataCenterSummaryVO summary = new SettlementDataCenterSummaryVO();
        summary.setTotalCount(totalCount == null ? 0L : totalCount);
        summary.setYesterdayEstimate(BigDecimal.ZERO);
        summary.setYesterdayDate("");
        summary.setYesterdayTrend(BigDecimal.ZERO);
        summary.setMonthEstimate(BigDecimal.ZERO);
        summary.setMonthLabel("");
        summary.setMonthTrend(BigDecimal.ZERO);
        summary.setTotalEstimate(BigDecimal.ZERO);

        if (metricRows == null || metricRows.isEmpty()) {
            return summary;
        }

        LocalDate dateFromValue = toLocalDate(dateFrom);
        LocalDate dateToValue = toLocalDate(dateTo);
        Map<LocalDate, BigDecimal> dayAmountMap = new HashMap<>();
        Map<String, List<MetricRow>> groupedRows = new HashMap<>();

        for (SettlementDataCenterMetricRowVO row : metricRows) {
            if (row == null || row.getStatDate() == null) {
                continue;
            }
            LocalDate statDate = LocalDate.parse(row.getStatDate());
            MetricRow metricRow = new MetricRow(
                    statDate,
                    String.valueOf(row.getProjectId()),
                    row.getContractId(),
                    bd(row.getDailyRevenue()),
                    bd(row.getCumulativeRevenue())
            );
            groupedRows.computeIfAbsent(metricRow.getProjectKey(), key -> new ArrayList<>()).add(metricRow);
            if (isInRange(statDate, dateFromValue, dateToValue)) {
                dayAmountMap.merge(statDate, metricRow.getDailyRevenue(), BigDecimal::add);
            }
        }

        if (dayAmountMap.isEmpty()) {
            return summary;
        }

        for (List<MetricRow> rows : groupedRows.values()) {
            rows.sort(Comparator.comparing(MetricRow::getStatDate));
        }

        LocalDate latestDate = dayAmountMap.keySet().stream()
                .max(LocalDate::compareTo)
                .orElse(null);
        LocalDate previousDate = latestDate == null ? null : dayAmountMap.keySet().stream()
                .filter(date -> date.isBefore(latestDate))
                .max(LocalDate::compareTo)
                .orElse(null);

        BigDecimal yesterdayEstimate = latestDate == null ? BigDecimal.ZERO : dayAmountMap.getOrDefault(latestDate, BigDecimal.ZERO);
        BigDecimal previousDayEstimate = previousDate == null ? BigDecimal.ZERO : dayAmountMap.getOrDefault(previousDate, BigDecimal.ZERO);

        Set<YearMonth> visibleMonths = new HashSet<>();
        for (LocalDate statDate : dayAmountMap.keySet()) {
            visibleMonths.add(YearMonth.from(statDate));
        }

        YearMonth latestMonth = visibleMonths.stream()
                .max(YearMonth::compareTo)
                .orElse(null);
        YearMonth previousMonth = latestMonth == null ? null : visibleMonths.stream()
                .filter(month -> month.isBefore(latestMonth))
                .max(YearMonth::compareTo)
                .orElse(null);

        BigDecimal totalEstimate = BigDecimal.ZERO;
        BigDecimal monthEstimate = BigDecimal.ZERO;
        BigDecimal previousMonthEstimate = BigDecimal.ZERO;
        for (List<MetricRow> rows : groupedRows.values()) {
            totalEstimate = totalEstimate.add(calcRangeContribution(rows, dateFromValue, dateToValue));
            if (latestMonth != null) {
                monthEstimate = monthEstimate.add(calcMonthContribution(rows, latestMonth, dateFromValue, dateToValue));
            }
            if (previousMonth != null) {
                previousMonthEstimate = previousMonthEstimate.add(calcMonthContribution(rows, previousMonth, dateFromValue, dateToValue));
            }
        }

        summary.setYesterdayEstimate(yesterdayEstimate);
        summary.setYesterdayDate(latestDate == null ? "" : latestDate.toString());
        summary.setYesterdayTrend(calcTrend(yesterdayEstimate, previousDayEstimate));
        summary.setMonthEstimate(monthEstimate);
        summary.setMonthLabel(latestMonth == null ? "" : latestMonth.toString());
        summary.setMonthTrend(calcTrend(monthEstimate, previousMonthEstimate));
        summary.setTotalEstimate(totalEstimate);
        return summary;
    }

    private boolean isInRange(LocalDate date, LocalDate dateFrom, LocalDate dateTo) {
        if (date == null) {
            return false;
        }
        if (dateFrom != null && date.isBefore(dateFrom)) {
            return false;
        }
        return dateTo == null || !date.isAfter(dateTo);
    }

    private BigDecimal calcRangeContribution(List<MetricRow> rows, LocalDate dateFrom, LocalDate dateTo) {
        MetricRow endRow = findLastOnOrBefore(rows, dateTo);
        if (endRow == null) {
            return BigDecimal.ZERO;
        }
        if (dateFrom != null && endRow.getStatDate().isBefore(dateFrom)) {
            return BigDecimal.ZERO;
        }
        MetricRow startBase = dateFrom == null ? null : findLastBefore(rows, dateFrom);
        return endRow.getCumulativeRevenue().subtract(startBase == null ? BigDecimal.ZERO : startBase.getCumulativeRevenue());
    }

    private BigDecimal calcMonthContribution(List<MetricRow> rows, YearMonth month, LocalDate dateFrom, LocalDate dateTo) {
        if (month == null) {
            return BigDecimal.ZERO;
        }
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        if (dateFrom != null && dateFrom.isAfter(start)) {
            start = dateFrom;
        }
        if (dateTo != null && dateTo.isBefore(end)) {
            end = dateTo;
        }
        if (end.isBefore(start)) {
            return BigDecimal.ZERO;
        }
        MetricRow endRow = findLastOnOrBefore(rows, end);
        if (endRow == null || endRow.getStatDate().isBefore(start)) {
            return BigDecimal.ZERO;
        }
        MetricRow startBase = findLastBefore(rows, start);
        return endRow.getCumulativeRevenue().subtract(startBase == null ? BigDecimal.ZERO : startBase.getCumulativeRevenue());
    }

    private MetricRow findLastOnOrBefore(List<MetricRow> rows, LocalDate date) {
        MetricRow result = null;
        for (MetricRow row : rows) {
            if (date != null && row.getStatDate().isAfter(date)) {
                break;
            }
            result = row;
        }
        return result;
    }

    private MetricRow findLastBefore(List<MetricRow> rows, LocalDate date) {
        MetricRow result = null;
        for (MetricRow row : rows) {
            if (!row.getStatDate().isBefore(date)) {
                break;
            }
            result = row;
        }
        return result;
    }

    private LocalDate toLocalDate(Integer statDate) {
        if (statDate == null) {
            return null;
        }
        String value = String.valueOf(statDate);
        if (value.length() != 8) {
            return null;
        }
        return LocalDate.parse(value, DateTimeFormatter.BASIC_ISO_DATE);
    }

    private BigDecimal calcTrend(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return bd(current).subtract(previous)
                .multiply(new BigDecimal("100"))
                .divide(previous, 2, RoundingMode.HALF_UP);
    }

    private static class MetricRow {
        private final LocalDate statDate;
        private final String projectId;
        private final Long contractId;
        private final BigDecimal dailyRevenue;
        private final BigDecimal cumulativeRevenue;

        private MetricRow(LocalDate statDate,
                          String projectId,
                          Long contractId,
                          BigDecimal dailyRevenue,
                          BigDecimal cumulativeRevenue) {
            this.statDate = statDate;
            this.projectId = projectId;
            this.contractId = contractId;
            this.dailyRevenue = dailyRevenue;
            this.cumulativeRevenue = cumulativeRevenue;
        }

        public LocalDate getStatDate() {
            return statDate;
        }

        public BigDecimal getDailyRevenue() {
            return dailyRevenue;
        }

        public BigDecimal getCumulativeRevenue() {
            return cumulativeRevenue;
        }

        public String getProjectKey() {
            return projectId + "_" + (contractId == null ? "0" : contractId);
        }
    }
}
