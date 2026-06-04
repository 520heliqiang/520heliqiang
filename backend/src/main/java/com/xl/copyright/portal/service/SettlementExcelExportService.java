package com.xl.copyright.portal.service;

import cn.hutool.core.convert.NumberChineseFormatter;
import com.xl.copyright.portal.mapper.IncomeMapper;
import com.xl.copyright.portal.vo.SettlementBillDetailVO;
import com.xl.copyright.portal.vo.SettlementTemplateMetricVO;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

@Service
public class SettlementExcelExportService {

    private static final DateTimeFormatter PERIOD_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter DATE_TEXT_FORMATTER = DateTimeFormatter.ofPattern("yyyy.MM.dd");
    private static final DateTimeFormatter COVER_RANGE_TEXT_FORMATTER = DateTimeFormatter.ofPattern("yyyy年M月d日");
    private static final DateTimeFormatter RANGE_TEXT_FORMATTER = DateTimeFormatter.ofPattern("yyyy年MM月dd日");

    private final IncomeMapper incomeMapper;

    public SettlementExcelExportService(IncomeMapper incomeMapper) {
        this.incomeMapper = incomeMapper;
    }

    public byte[] generate(SettlementBillDetailVO detail) {
        YearMonth period = YearMonth.parse(detail.getSettlementPeriod(), PERIOD_FORMATTER);
        SettlementTemplateMetricVO metric = incomeMapper.selectSettlementTemplateMetric(
                detail.getMemberId(),
                detail.getContractId(),
                detail.getProjectId(),
                detail.getContractType(),
                detail.getSettlementPeriod()
        );
        if (metric == null) {
            metric = new SettlementTemplateMetricVO();
        }
        try (InputStream inputStream = new ClassPathResource("templates/settlement/settlement-bill-template.xlsx").getInputStream();
             XSSFWorkbook workbook = new XSSFWorkbook(inputStream);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            fillCoverSheet(workbook.getSheet("结算单"), detail, period);
            fillDetailSheet(workbook.getSheet("结算明细"), detail, metric, period);
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            evaluator.evaluateAll();
            workbook.setForceFormulaRecalculation(true);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("生成结算单 Excel 失败", e);
        }
    }

    private void fillCoverSheet(Sheet sheet, SettlementBillDetailVO detail, YearMonth period) {
        LocalDate printDate = LocalDate.now();
        LocalDate startDate = period.atDay(1);
        LocalDate endDate = period.atEndOfMonth();

        setString(sheet, "A1", safe(detail.getDramaTitle()) + "--分成结算确认函（分成款）");
        setString(sheet, "A3", safe(detail.getPayeeEntity()));
        setString(sheet, "B3", safe(detail.getDramaTitle()));
        setString(sheet, "C3", startDate.format(COVER_RANGE_TEXT_FORMATTER) + "-" + endDate.format(COVER_RANGE_TEXT_FORMATTER));
        setString(sheet, "E3", shareText(detail));
        setNumeric(sheet, "C4", zero(detail.getCooperationProfit()));
        setNumeric(sheet, "E4", zero(detail.getMonthlySettlementAmount()));
        setNumeric(sheet, "E5", zero(detail.getMonthlySettlementAmount()));
        setNumeric(sheet, "E6", zero(detail.getMonthlySettlementAmount()));
        setString(sheet, "A9", invoiceText(detail));
        setString(sheet, "A11", payeeText(detail));
        setString(sheet, "E7", moneyUpper(detail.getMonthlySettlementAmount()));
        setString(sheet, "A13", "盖章：\n日期：" + printDate.format(DATE_TEXT_FORMATTER));
    }

    private void fillDetailSheet(Sheet sheet,
                                 SettlementBillDetailVO detail,
                                 SettlementTemplateMetricVO metric,
                                 YearMonth period) {
        String workType = "text".equals(detail.getContractType()) ? "剧本" : "短剧";
        java.time.LocalDate startDate = period.atDay(1);
        java.time.LocalDate endDate = period.atEndOfMonth();
        BigDecimal monthlySettlementAmount = zero(detail.getMonthlySettlementAmount());
        BigDecimal shareRatio = zero(detail.getShareRatio()).divide(new BigDecimal("100"), 8, RoundingMode.HALF_UP);
        BigDecimal nativePaidRevenue = zero(metric.getNativePaidRevenue());
        BigDecimal nativeFreeRevenue = zero(metric.getNativeFreeRevenue());
        BigDecimal nativeNaturalRevenue = zero(detail.getNativeRevenue())
                .subtract(nativePaidRevenue)
                .subtract(nativeFreeRevenue);
        if (nativeNaturalRevenue.compareTo(BigDecimal.ZERO) < 0) {
            nativeNaturalRevenue = BigDecimal.ZERO;
        }
        BigDecimal miniAppNetRevenue = zero(detail.getMiniAppPaidRevenue())
                .subtract(zero(detail.getMiniAppPaidCost()))
                .add(zero(detail.getMiniAppFreeRevenue()))
                .subtract(zero(detail.getMiniAppFreeCost()));
        BigDecimal incomeAfterTrafficCost = zero(detail.getNativeRevenue())
                .subtract(zero(detail.getNativePaidCost()))
                .subtract(zero(detail.getNativeFreeCost()))
                .add(zero(detail.getHongguoRevenue()))
                .add(zero(detail.getPddSettleRevenue()))
                .add(miniAppNetRevenue);
        BigDecimal bandwidthCost = zero(detail.getBandwidthCost());
        BigDecimal serviceFee = zero(detail.getServiceFee());
        BigDecimal formulaShareBase = shareRatio.compareTo(BigDecimal.ZERO) > 0
                ? monthlySettlementAmount.divide(shareRatio, 8, RoundingMode.HALF_UP)
                : monthlySettlementAmount;
        BigDecimal laborServiceCost = incomeAfterTrafficCost
                .subtract(bandwidthCost)
                .subtract(serviceFee)
                .subtract(formulaShareBase);
        setString(sheet, "A1", workType + "《" + safe(detail.getDramaTitle()) + "》发行收入结算单 \n（"
                + startDate.format(RANGE_TEXT_FORMATTER) + "-" + endDate.format(RANGE_TEXT_FORMATTER) + "）");

        setNumeric(sheet, "E3", nativePaidRevenue);
        setNumeric(sheet, "E4", zero(detail.getNativePaidCost()));
        setNumeric(sheet, "E5", nativeFreeRevenue);
        setNumeric(sheet, "E6", zero(detail.getNativeFreeCost()));
        setNumeric(sheet, "E8", nativeNaturalRevenue);
        setNumeric(sheet, "E10", zero(detail.getHongguoRevenue()));
        setNumeric(sheet, "E11", zero(detail.getPddSettleRevenue()));
        setNumeric(sheet, "E12", zero(detail.getMiniAppPaidRevenue()));
        setNumeric(sheet, "E13", zero(detail.getMiniAppPaidCost()));
        setNumeric(sheet, "E14", zero(detail.getMiniAppFreeRevenue()));
        setNumeric(sheet, "E15", zero(detail.getMiniAppFreeCost()));
        setNumeric(sheet, "E19", BigDecimal.ZERO);
        setNumeric(sheet, "E20", BigDecimal.ZERO);
        setNumeric(sheet, "E22", bandwidthCost);
        setNumeric(sheet, "E23", serviceFee);
        setNumeric(sheet, "E24", laborServiceCost);
        setNumeric(sheet, "E28", shareRatio);
    }

    private void setString(Sheet sheet, String cellRef, String value) {
        Cell cell = cell(sheet, cellRef);
        cell.setCellType(CellType.STRING);
        cell.setCellValue(value == null ? "" : value);
    }

    private void setNumeric(Sheet sheet, String cellRef, BigDecimal value) {
        Cell cell = cell(sheet, cellRef);
        cell.setCellType(CellType.NUMERIC);
        cell.setCellValue(zero(value).doubleValue());
    }

    private void setFormula(Sheet sheet, String cellRef, String formula) {
        cell(sheet, cellRef).setCellFormula(formula);
    }

    private Cell cell(Sheet sheet, String cellRef) {
        int[] rc = parseCellRef(cellRef);
        Row row = sheet.getRow(rc[0]);
        if (row == null) {
            row = sheet.createRow(rc[0]);
        }
        Cell cell = row.getCell(rc[1]);
        return cell != null ? cell : row.createCell(rc[1]);
    }

    private int[] parseCellRef(String cellRef) {
        int col = 0;
        int i = 0;
        while (i < cellRef.length() && Character.isLetter(cellRef.charAt(i))) {
            col = col * 26 + (Character.toUpperCase(cellRef.charAt(i)) - 'A' + 1);
            i++;
        }
        int row = Integer.parseInt(cellRef.substring(i));
        return new int[]{row - 1, col - 1};
    }

    private String shareText(SettlementBillDetailVO detail) {
        BigDecimal shareRatio = zero(detail.getShareRatio()).setScale(2, RoundingMode.HALF_UP);
        if (shareRatio.compareTo(BigDecimal.ZERO) <= 0) {
            return safe(detail.getShareMethod());
        }
        return "净利" + shareRatio.stripTrailingZeros().toPlainString() + "%";
    }

    private String invoiceText(SettlementBillDetailVO detail) {
        return "开票类型：" + safe(detail.getInvoiceType())
                + "，税点【" + zero(detail.getTaxRate()).stripTrailingZeros().toPlainString() + "%】\n"
                + "开票内容：" + safe(detail.getInvoiceContent()) + "\n"
                + "名称：" + safe(detail.getPayerEntity()) + "\n"
                + "纳税人识别号：" + safe(detail.getPayerTaxNo()) + "\n"
                + "开户行及账号 ：" + safe(detail.getPayerBank()) + safe(detail.getPayerAccount()) + "\n"
                + "地址：" + safe(detail.getPayerAddress()) + safe(detail.getPayerPhone());
    }

    private String payeeText(SettlementBillDetailVO detail) {
        return "收款方账户名：" + safe(detail.getPayeeEntity()) + "\n"
                + "收款银行名称：" + safe(detail.getPayeeBank()) + "\n"
                + "收款银行账号：" + safe(detail.getPayeeAccount());
    }

    private String moneyUpper(BigDecimal amount) {
        return NumberChineseFormatter.format(zero(amount).setScale(2, RoundingMode.HALF_UP).doubleValue(), false, true);
    }

    private BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
