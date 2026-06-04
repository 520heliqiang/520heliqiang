package com.xl.copyright.portal.service;

import cn.hutool.core.convert.NumberChineseFormatter;
import com.xl.copyright.portal.vo.SettlementBillDetailItemVO;
import com.xl.copyright.portal.vo.SettlementBillDetailVO;
import org.apache.fontbox.ttf.TrueTypeCollection;
import org.apache.fontbox.ttf.TrueTypeFont;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class SettlementPdfService {

    private static final float PAGE_WIDTH = PDRectangle.A4.getWidth();
    private static final float PAGE_HEIGHT = PDRectangle.A4.getHeight();
    private static final float MARGIN = 42F;
    private static final float CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    /** 类路径字体（打进 JAR 的资源），优先加载 */
    private static final List<String> CLASSPATH_FONTS = Arrays.asList(
            "/fonts/Songti.ttc",
            "/fonts/NotoSansSC-Regular.ttf",
            "/fonts/NotoSansCJKsc-Regular.otf"
    );
    /** 系统字体备选，按常见平台排序 */
    private static final List<String> SYSTEM_FONTS = Arrays.asList(
            "C:/Windows/Fonts/simsun.ttc",
            "C:/Windows/Fonts/msyh.ttc",
            "/Library/Fonts/Songti.ttc",
            "/System/Library/Fonts/STSong.otf",
            "/System/Library/Fonts/STHeiti Medium.ttc",
            "/System/Library/Fonts/STHeiti Light.ttc",
            "/usr/share/fonts/truetype/arphic/uming.ttc",
            "/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc",
            "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
    );

    public byte[] generate(SettlementBillDetailVO detail) {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PDFont font = loadFont(document);
            renderSummaryPage(document, font, detail);
            document.save(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("生成结算单 PDF 失败", e);
        }
    }

    private void renderSummaryPage(PDDocument document, PDFont font, SettlementBillDetailVO detail) throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);

        try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
            float y = PAGE_HEIGHT - MARGIN;

            drawCenteredText(stream, font, titleText(detail), 18, y, new Color(29, 33, 41));
            y -= 18;
            drawCenteredText(stream, font, "结算单号：" + safe(detail.getSettlementNo()), 10, y, new Color(134, 144, 156));
            y -= 26;

            y = drawInfoTable(stream, font, y, detail);
            y -= 14;

            y = drawAmountCards(stream, font, y, detail);
            y -= 14;

            y = drawTextBlock(
                    stream,
                    font,
                    y,
                    "开票信息",
                    Arrays.asList(
                            "开票类型：" + safe(detail.getInvoiceType()),
                            "税点：" + percentText(detail.getTaxRate()),
                            "开票内容：" + safe(detail.getInvoiceContent()),
                            "付款主体：" + safe(detail.getPayerEntity()),
                            "纳税人识别号：" + safe(detail.getPayerTaxNo()),
                            "开户行及账号：" + bankAccountText(detail),
                            "地址及电话：" + joinWithDivider(detail.getPayerAddress(), detail.getPayerPhone())
                    )
            );
            y -= 12;

            y = drawTextBlock(
                    stream,
                    font,
                    y,
                    "收款结算账户",
                    Arrays.asList(
                            "收款方账户名：" + safe(detail.getPayeeEntity()),
                            "收款银行名称：" + safe(detail.getPayeeBank()),
                            "收款银行账号：" + safe(detail.getPayeeAccount())
                    )
            );
            y -= 12;

            y = drawStatementBlock(stream, font, y);
            y -= 18;

            String footer = "生成时间：" + LocalDate.now().format(DATE_FORMATTER)
                    + "    结算状态：" + statusLabel(detail.getSettlementStatus());
            drawText(stream, font, footer, 9, MARGIN, Math.max(y, 44), new Color(134, 144, 156));
        }
    }

    private void renderDetailPages(PDDocument document, PDFont font, SettlementBillDetailVO detail) throws IOException {
        List<SettlementBillDetailItemVO> items = detail.getItems() == null ? new ArrayList<SettlementBillDetailItemVO>() : detail.getItems();
        float[] widths = new float[]{110F, 108F, 84F, 74F, 74F, 48F};
        String[] headers = new String[]{"短剧名称", "合同编号", "平台", "充值金额", "结算金额", "分成比例"};

        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        PDPageContentStream stream = new PDPageContentStream(document, page);

        try {
            float y = PAGE_HEIGHT - MARGIN;
            y = drawDetailPageHeader(stream, font, y, detail);
            y -= 12;
            y = drawTableHeader(stream, font, MARGIN, y, widths, headers);

            BigDecimal totalRecharge = BigDecimal.ZERO;
            BigDecimal totalSettlement = BigDecimal.ZERO;

            for (SettlementBillDetailItemVO item : items) {
                RowData row = new RowData(
                        safe(item.getDramaTitle()),
                        safe(item.getContractNo()),
                        safe(item.getPlatformName()),
                        money(item.getRechargeAmount()),
                        money(item.getSettlementAmount()),
                        percentText(item.getShareRatio())
                );
                float rowHeight = rowHeight(font, 10, widths, row);
                if (y - rowHeight < 90) {
                    stream.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    stream = new PDPageContentStream(document, page);
                    y = PAGE_HEIGHT - MARGIN;
                    y = drawDetailPageHeader(stream, font, y, detail);
                    y -= 12;
                    y = drawTableHeader(stream, font, MARGIN, y, widths, headers);
                }
                y = drawTableRow(stream, font, MARGIN, y, widths, row, rowHeight, false);
                totalRecharge = totalRecharge.add(zero(item.getRechargeAmount()));
                totalSettlement = totalSettlement.add(zero(item.getSettlementAmount()));
            }

            RowData totalRow = new RowData(
                    "合计",
                    "—",
                    "—",
                    money(totalRecharge),
                    money(totalSettlement),
                    "—"
            );
            float totalHeight = rowHeight(font, 10, widths, totalRow);
            if (y - totalHeight < 90) {
                stream.close();
                page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                stream = new PDPageContentStream(document, page);
                y = PAGE_HEIGHT - MARGIN;
                y = drawDetailPageHeader(stream, font, y, detail);
                y -= 12;
                y = drawTableHeader(stream, font, MARGIN, y, widths, headers);
            }
            y = drawTableRow(stream, font, MARGIN, y, widths, totalRow, totalHeight, true);

            y -= 16;
            List<String> notes = Arrays.asList(
                    "说明：本页为系统按平台与结算明细汇总生成，仅用于确认当期结算信息。",
                    "若结算信息与合同约定不一致，请以双方确认后的结算规则为准。"
            );
            drawTextBlock(stream, font, y, "结算依据说明", notes);
        } finally {
            stream.close();
        }
    }

    private float drawInfoTable(PDPageContentStream stream, PDFont font, float topY, SettlementBillDetailVO detail) throws IOException {
        float[] widths = new float[]{72F, 146F, 72F, 146F};
        float rowHeight = 28F;
        float x = MARGIN;
        float y = topY;

        RowData row1 = new RowData(
                "合同编号", safe(detail.getContractNo()),
                "剧名", safe(detail.getDramaTitle())
        );
        RowData row2 = new RowData(
                "结算周期", settlementPeriodLabel(detail.getSettlementPeriod()),
                "合作方式", cooperationText(detail)
        );
        RowData row3 = new RowData(
                "付款主体", safe(detail.getPayerEntity()),
                "收款主体", safe(detail.getPayeeEntity())
        );
        RowData row4 = new RowData(
                "到账日期", dateText(detail.getPaymentDate()),
                "结算状态", statusLabel(detail.getSettlementStatus())
        );
        RowData row5 = new RowData(
                "税损金额", money(detail.getTaxLossAmount()),
                "结算金额", money(detail.getSettlementAmount())
        );

        for (RowData row : Arrays.asList(row1, row2, row3, row4, row5)) {
            float currentX = x;
            for (int i = 0; i < widths.length; i++) {
                drawRect(stream, currentX, y - rowHeight, widths[i], rowHeight, Color.WHITE, new Color(229, 230, 235));
                currentX += widths[i];
            }
            currentX = x;
            for (int i = 0; i < row.values.length; i++) {
                Color textColor = i % 2 == 0 ? new Color(134, 144, 156) : new Color(29, 33, 41);
                drawText(stream, font, row.values[i], 10, currentX + 8, y - 18, textColor);
                currentX += widths[i];
            }
            y -= rowHeight;
        }
        return y;
    }

    private float drawAmountCards(PDPageContentStream stream, PDFont font, float topY, SettlementBillDetailVO detail) throws IOException {
        float y = topY;

        drawRect(stream, MARGIN, y - 52F, CONTENT_WIDTH, 52F, new Color(247, 248, 250), new Color(229, 230, 235));
        drawText(stream, font, "总结算金额（人民币）", 11, MARGIN + 14, y - 18, new Color(78, 89, 105));
        drawText(stream, font, money(detail.getSettlementAmount()), 18, MARGIN + 14, y - 40, new Color(29, 33, 41));
        drawText(stream, font, "金额大写：" + moneyUpper(detail.getSettlementAmount()), 10, MARGIN + 240, y - 24, new Color(78, 89, 105));
        drawText(stream, font, "税损金额：" + money(detail.getTaxLossAmount()) + "    税率：" + percentText(detail.getTaxRate()), 10, MARGIN + 240, y - 40, new Color(78, 89, 105));
        return y - 52F;
    }

    private float drawStatementBlock(PDPageContentStream stream, PDFont font, float topY) throws IOException {
        float boxHeight = 78F;
        drawRect(stream, MARGIN, topY - boxHeight, CONTENT_WIDTH, boxHeight, Color.WHITE, new Color(229, 230, 235));
        List<String> lines = wrapText(
                font,
                "我公司对上述结算信息无异议，并确认本结算单所列内容可作为当期结算依据。请贵司核对并按流程完成发票与付款处理。",
                10,
                CONTENT_WIDTH - 24
        );
        float y = topY - 18;
        for (String line : lines) {
            drawText(stream, font, line, 10, MARGIN + 12, y, new Color(78, 89, 105));
            y -= 15;
        }
        drawText(stream, font, "盖章：", 10, MARGIN + 12, topY - boxHeight + 22, new Color(78, 89, 105));
        drawText(stream, font, "日期：", 10, MARGIN + 220, topY - boxHeight + 22, new Color(78, 89, 105));
        return topY - boxHeight;
    }

    private float drawTextBlock(PDPageContentStream stream,
                                PDFont font,
                                float topY,
                                String title,
                                List<String> lines) throws IOException {
        float titleHeight = 24F;
        float lineHeight = 15F;
        float boxHeight = 16F + lines.size() * lineHeight + 14F;
        drawRect(stream, MARGIN, topY - titleHeight, CONTENT_WIDTH, titleHeight, new Color(247, 248, 250), new Color(229, 230, 235));
        drawText(stream, font, title, 11, MARGIN + 10, topY - 16, new Color(29, 33, 41));
        drawRect(stream, MARGIN, topY - titleHeight - boxHeight, CONTENT_WIDTH, boxHeight, Color.WHITE, new Color(229, 230, 235));

        float y = topY - titleHeight - 16F;
        for (String line : lines) {
            List<String> wrapped = wrapText(font, line, 10, CONTENT_WIDTH - 24);
            for (String wrap : wrapped) {
                drawText(stream, font, wrap, 10, MARGIN + 12, y, new Color(78, 89, 105));
                y -= lineHeight;
            }
        }
        return topY - titleHeight - boxHeight;
    }

    private float drawDetailPageHeader(PDPageContentStream stream, PDFont font, float topY, SettlementBillDetailVO detail) throws IOException {
        drawCenteredText(stream, font, "结算依据", 16, topY, new Color(29, 33, 41));
        topY -= 20;
        drawText(
                stream,
                font,
                "结算单号：" + safe(detail.getSettlementNo())
                        + "    剧名：" + safe(detail.getDramaTitle())
                        + "    结算周期：" + settlementPeriodLabel(detail.getSettlementPeriod()),
                10,
                MARGIN,
                topY,
                new Color(78, 89, 105)
        );
        return topY - 12;
    }

    private float drawTableHeader(PDPageContentStream stream,
                                  PDFont font,
                                  float startX,
                                  float topY,
                                  float[] widths,
                                  String[] headers) throws IOException {
        float rowHeight = 24F;
        float x = startX;
        for (int i = 0; i < headers.length; i++) {
            drawRect(stream, x, topY - rowHeight, widths[i], rowHeight, new Color(247, 248, 250), new Color(229, 230, 235));
            drawText(stream, font, headers[i], 10, x + 6, topY - 16, new Color(78, 89, 105));
            x += widths[i];
        }
        return topY - rowHeight;
    }

    private float drawTableRow(PDPageContentStream stream,
                               PDFont font,
                               float startX,
                               float topY,
                               float[] widths,
                               RowData row,
                               float rowHeight,
                               boolean highlight) throws IOException {
        float x = startX;
        Color fillColor = highlight ? new Color(250, 250, 250) : Color.WHITE;
        Color borderColor = new Color(229, 230, 235);
        Color textColor = new Color(29, 33, 41);
        Color amountColor = new Color(22, 93, 255);
        for (int i = 0; i < widths.length; i++) {
            drawRect(stream, x, topY - rowHeight, widths[i], rowHeight, fillColor, borderColor);
            List<String> lines = wrapText(font, row.values[i], 10, widths[i] - 10);
            float textY = topY - 14;
            for (String line : lines) {
                Color color = i >= 3 && i <= 4 ? amountColor : textColor;
                if (highlight) {
                    color = i == 4 ? new Color(0, 180, 42) : textColor;
                }
                drawText(stream, font, line, 10, x + 5, textY, color);
                textY -= 13;
            }
            x += widths[i];
        }
        return topY - rowHeight;
    }

    private float rowHeight(PDFont font, float fontSize, float[] widths, RowData row) throws IOException {
        int maxLines = 1;
        for (int i = 0; i < widths.length; i++) {
            maxLines = Math.max(maxLines, wrapText(font, row.values[i], fontSize, widths[i] - 10).size());
        }
        return Math.max(24F, 10F + maxLines * 13F);
    }

    private void drawRect(PDPageContentStream stream,
                          float x,
                          float y,
                          float width,
                          float height,
                          Color fillColor,
                          Color borderColor) throws IOException {
        stream.setNonStrokingColor(fillColor);
        stream.addRect(x, y, width, height);
        stream.fill();
        stream.setStrokingColor(borderColor);
        stream.addRect(x, y, width, height);
        stream.stroke();
    }

    private void drawCenteredText(PDPageContentStream stream,
                                  PDFont font,
                                  String text,
                                  float fontSize,
                                  float y,
                                  Color color) throws IOException {
        float textWidth = width(font, text, fontSize);
        drawText(stream, font, text, fontSize, (PAGE_WIDTH - textWidth) / 2F, y, color);
    }

    private void drawText(PDPageContentStream stream,
                          PDFont font,
                          String text,
                          float fontSize,
                          float x,
                          float y,
                          Color color) throws IOException {
        stream.beginText();
        stream.setNonStrokingColor(color);
        stream.setFont(font, fontSize);
        stream.newLineAtOffset(x, y);
        stream.showText(text == null ? "" : text);
        stream.endText();
    }

    private List<String> wrapText(PDFont font, String text, float fontSize, float maxWidth) throws IOException {
        List<String> lines = new ArrayList<>();
        String value = safe(text);
        for (String paragraph : value.split("\\n")) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            StringBuilder current = new StringBuilder();
            for (int i = 0; i < paragraph.length(); i++) {
                char ch = paragraph.charAt(i);
                String candidate = current.toString() + ch;
                if (width(font, candidate, fontSize) > maxWidth && current.length() > 0) {
                    lines.add(current.toString());
                    current = new StringBuilder(String.valueOf(ch));
                } else {
                    current.append(ch);
                }
            }
            if (current.length() > 0) {
                lines.add(current.toString());
            }
        }
        return lines.isEmpty() ? Arrays.asList("") : lines;
    }

    private float width(PDFont font, String text, float fontSize) throws IOException {
        return font.getStringWidth(text) / 1000F * fontSize;
    }

    private PDFont loadFont(PDDocument document) throws IOException {
        // 1. 优先从 classpath（JAR 内嵌资源）加载
        for (String path : CLASSPATH_FONTS) {
            try (InputStream is = getClass().getResourceAsStream(path)) {
                if (is != null) {
                    PDFont font = tryLoadFont(document, path, is);
                    if (font != null) return font;
                }
            } catch (Exception ignored) {
            }
        }
        // 2. 回退到系统字体
        for (String path : SYSTEM_FONTS) {
            if (!Files.exists(Paths.get(path))) {
                continue;
            }
            try (InputStream is = new FileInputStream(new File(path))) {
                PDFont font = tryLoadFont(document, path, is);
                if (font != null) return font;
            } catch (Exception ignored) {
            }
        }
        return PDType1Font.HELVETICA;
    }

    /**
     * 根据文件扩展名决定加载方式：
     * .ttc 需要通过 TrueTypeCollection 提取第一个字体，
     * .ttf/.otf 直接加载。
     */
    private PDFont tryLoadFont(PDDocument document, String path, InputStream is) {
        try {
            if (path.toLowerCase().endsWith(".ttc")) {
                TrueTypeCollection ttc = new TrueTypeCollection(is);
                final TrueTypeFont[] holder = {null};
                ttc.processAllFonts(ttf -> {
                    if (holder[0] == null) holder[0] = ttf;
                });
                if (holder[0] != null) {
                    return PDType0Font.load(document, holder[0], true);
                }
                return null;
            } else {
                return PDType0Font.load(document, is);
            }
        } catch (Exception e) {
            return null;
        }
    }

    private String titleText(SettlementBillDetailVO detail) {
        return safe(detail.getDramaTitle()) + " - 结算确认函（结算款）";
    }

    private String cooperationText(SettlementBillDetailVO detail) {
        return authTypeLabel(detail.getAuthType());
    }

    private String authTypeLabel(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "—";
        }
        switch (value) {
            case "exclusive":
                return "独家授权";
            case "non_exclusive":
                return "非独家授权";
            case "buyout":
                return "买断版权";
            case "joint":
                return "联合开发";
            default:
                return value;
        }
    }

    private String settlementPeriodLabel(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "—";
        }
        if (value.matches("^\\d{4}-\\d{2}$")) {
            return value + " 月";
        }
        return value;
    }

    private String statusLabel(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "—";
        }
        switch (value) {
            case "pending":
                return "可提现";
            case "processing":
                return "提现中";
            case "withdrawn":
                return "已提现";
            default:
                return value;
        }
    }

    private String joinWithDivider(String left, String right) {
        if ((left == null || left.trim().isEmpty()) && (right == null || right.trim().isEmpty())) {
            return "—";
        }
        if (left == null || left.trim().isEmpty()) {
            return right;
        }
        if (right == null || right.trim().isEmpty()) {
            return left;
        }
        return left + " / " + right;
    }

    private String bankAccountText(SettlementBillDetailVO detail) {
        String bank = detail.getPayerBank();
        String account = detail.getPayerAccount();
        if ((bank == null || bank.trim().isEmpty()) && (account == null || account.trim().isEmpty())) {
            return "—";
        }
        if (bank == null || bank.trim().isEmpty()) {
            return "账号:" + account;
        }
        if (account == null || account.trim().isEmpty()) {
            return bank;
        }
        return bank + " 账号:" + account;
    }

    private String dateText(LocalDate date) {
        return date == null ? "待到账" : date.format(DATE_FORMATTER);
    }

    private String money(BigDecimal amount) {
        return zero(amount).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String moneyUpper(BigDecimal amount) {
        BigDecimal value = zero(amount).setScale(2, RoundingMode.HALF_UP);
        return NumberChineseFormatter.format(value.doubleValue(), false, true);
    }

    private String percentText(BigDecimal value) {
        if (value == null) {
            return "—";
        }
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString() + "%";
    }

    private BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value.trim();
    }

    private static class RowData {
        private final String[] values;

        private RowData(String... values) {
            this.values = values;
        }
    }
}
