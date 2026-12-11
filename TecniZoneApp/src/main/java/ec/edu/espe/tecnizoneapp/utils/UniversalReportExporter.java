package ec.edu.espe.tecnizoneapp.utils;

import java.awt.Color;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

/**
 * Single reusable exporter that receives headers and rows and outputs either
 * an Excel-friendly UTF-8 BOM CSV or a formatted landscape PDF via PDFBox.
 *
 * @author CodeX3Team, @ESPE
 */
public final class UniversalReportExporter {

    private static final String TEXT_COLUMN_GAP = "  ";
    private static final float MARGIN = 36f;
    private static final float ROW_HEIGHT = 18f;
    private static final Color HEADER_BG = new Color(27, 54, 93);
    private static final Color ZEBRA_BG = new Color(242, 245, 250);
    private static final Color BORDER_COLOR = new Color(205, 212, 222);

    private UniversalReportExporter() {
    }

    /**
     * PB-09: plain text report with a title, the generation date and the
     * columns aligned so it can be read in any text editor.
     */
    public static void exportText(
            File file,
            String title,
            String subtitle,
            String[] headers,
            List<String[]> rows) throws IOException {

        ensureParent(file);

        int[] widths = columnWidths(headers, rows);
        String separator = "-".repeat(totalWidth(widths));

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            writeLine(writer, title.toUpperCase());
            writeLine(writer, subtitle);
            writeLine(writer, "Generado: "
                    + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
            writeLine(writer, separator);
            writeLine(writer, formatTextRow(headers, widths));
            writeLine(writer, separator);

            for (String[] row : rows) {
                writeLine(writer, formatTextRow(row, widths));
            }

            writeLine(writer, separator);
            writeLine(writer, "Total de registros: " + rows.size());
        }
    }

    private static int[] columnWidths(String[] headers, List<String[]> rows) {

        int[] widths = new int[headers.length];

        for (int column = 0; column < headers.length; column++) {

            widths[column] = headers[column].length();

            for (String[] row : rows) {

                if (column < row.length && row[column] != null) {
                    widths[column] = Math.max(widths[column], row[column].length());
                }
            }
        }

        return widths;
    }

    private static int totalWidth(int[] widths) {

        int total = 0;

        for (int width : widths) {
            total += width + TEXT_COLUMN_GAP.length();
        }

        return total;
    }

    private static String formatTextRow(String[] values, int[] widths) {

        StringBuilder line = new StringBuilder();

        for (int column = 0; column < widths.length; column++) {

            String value = column < values.length && values[column] != null
                    ? values[column]
                    : "";

            line.append(String.format("%-" + widths[column] + "s", value))
                    .append(TEXT_COLUMN_GAP);
        }

        return line.toString().stripTrailing();
    }

    private static void writeLine(BufferedWriter writer, String text) throws IOException {

        writer.write(text);
        writer.newLine();
    }

    public static void exportCsv(
            File file,
            String[] headers,
            List<String[]> rows) throws IOException {

        ensureParent(file);
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write('\uFEFF');
            writeCsvRow(writer, headers);
            for (String[] row : rows) {
                writeCsvRow(writer, row);
            }
        }
    }

    public static void appendCsvRow(
            File file,
            String[] headers,
            String[] row) throws IOException {

        ensureParent(file);
        boolean writeHeader = !file.exists() || file.length() == 0;
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8))) {
            if (writeHeader) {
                writer.write('\uFEFF');
                writeCsvRow(writer, headers);
            }
            writeCsvRow(writer, row);
        }
    }

    private static void writeCsvRow(BufferedWriter writer, String[] values) throws IOException {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                writer.write(',');
            }
            writer.write(escapeCsv(values[i]));
        }
        writer.newLine();
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }

    public static void exportPdf(
            File file,
            String title,
            String subtitle,
            String[] headers,
            List<String[]> rows) throws IOException {

        ensureParent(file);
        PDRectangle landscape = new PDRectangle(
                PDRectangle.A4.getHeight(),
                PDRectangle.A4.getWidth());

        try (PDDocument doc = new PDDocument()) {
            PDFont fontBold = PDType1Font.HELVETICA_BOLD;
            PDFont fontRegular = PDType1Font.HELVETICA;
            float tableWidth = landscape.getWidth() - (MARGIN * 2);
            float colWidth = tableWidth / Math.max(1, headers.length);

            int rowIndex = 0;
            int pageNum = 0;
            int rowOffset = 0;

            do {
                pageNum++;
                PDPage page = new PDPage(landscape);
                doc.addPage(page);

                try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                    float y = landscape.getHeight() - MARGIN;

                    cs.setNonStrokingColor(HEADER_BG);
                    cs.addRect(MARGIN, y - 42, tableWidth, 42);
                    cs.fill();

                    cs.beginText();
                    cs.setNonStrokingColor(Color.WHITE);
                    cs.setFont(fontBold, 14);
                    cs.newLineAtOffset(MARGIN + 10, y - 18);
                    cs.showText(sanitizePdfText(AppConstants.COMPANY_NAME + " - " + title));
                    cs.endText();

                    String meta = (subtitle == null ? "" : subtitle + "  |  ")
                            + "Generado: "
                            + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date())
                            + "  |  Pagina " + pageNum;
                    cs.beginText();
                    cs.setNonStrokingColor(new Color(220, 230, 242));
                    cs.setFont(fontRegular, 8.5f);
                    cs.newLineAtOffset(MARGIN + 10, y - 33);
                    cs.showText(sanitizePdfText(meta));
                    cs.endText();

                    y -= 54;

                    List<List<String>> headerLines = wrapRow(headers, headers.length, fontBold, 8.5f, colWidth - 6);
                    float headerHeight = Math.max(ROW_HEIGHT, lineCount(headerLines) * 11f + 6f);
                    if (headerHeight > y - MARGIN - 30) {
                        throw new IOException("Report headers exceed page height");
                    }
                    cs.setNonStrokingColor(new Color(45, 82, 130));
                    cs.addRect(MARGIN, y - headerHeight, tableWidth, headerHeight);
                    cs.fill();
                    drawLines(cs, headerLines, fontBold, 8.5f, Color.WHITE, colWidth, y, 0, lineCount(headerLines));
                    y -= headerHeight;

                    while (rowIndex < rows.size()) {
                        List<List<String>> cells = wrapRow(rows.get(rowIndex), headers.length, fontRegular, 8f, colWidth - 6);
                        int total = lineCount(cells);
                        int capacity = (int) ((y - MARGIN - 15 - 6) / 11f);
                        if (capacity < 1) break;
                        int count = Math.min(capacity, total - rowOffset);
                        float height = count * 11f + 6f;
                        if (rowIndex % 2 == 1) {
                            cs.setNonStrokingColor(ZEBRA_BG);
                            cs.addRect(MARGIN, y - height, tableWidth, height);
                            cs.fill();
                        }
                        drawLines(cs, cells, fontRegular, 8f, Color.DARK_GRAY, colWidth, y, rowOffset, count);
                        cs.setStrokingColor(BORDER_COLOR);
                        cs.setLineWidth(0.4f);
                        cs.moveTo(MARGIN, y - height);
                        cs.lineTo(MARGIN + tableWidth, y - height);
                        cs.stroke();
                        y -= height;
                        rowOffset += count;
                        if (rowOffset == total) {
                            rowIndex++;
                            rowOffset = 0;
                        } else break;
                    }
                }
            } while (rowIndex < rows.size());

            doc.save(file);
        }
    }

    private static List<List<String>> wrapRow(String[] row, int columns, PDFont font, float size, float width) throws IOException {
        List<List<String>> result = new ArrayList<>();
        for (int c = 0; c < columns; c++) {
            String raw = c < row.length && row[c] != null ? row[c] : "";
            List<String> lines = new ArrayList<>();
            for (String paragraph : raw.split("\\R", -1)) {
                String remaining = sanitizePdfText(paragraph);
                while (!remaining.isEmpty()) {
                    int end = 0;
                    while (end < remaining.length() && font.getStringWidth(remaining.substring(0, end + 1)) * size / 1000f <= width) end++;
                    if (end == 0) throw new IOException("Report column too narrow");
                    if (end < remaining.length()) {
                        int space = remaining.lastIndexOf(' ', end - 1);
                        if (space > 0) end = space + 1;
                    }
                    lines.add(remaining.substring(0, end));
                    remaining = remaining.substring(end);
                }
                if (paragraph.isEmpty()) lines.add("");
            }
            if (lines.isEmpty()) lines.add("");
            result.add(lines);
        }
        return result;
    }

    private static int lineCount(List<List<String>> cells) {
        return cells.stream().mapToInt(List::size).max().orElse(1);
    }

    private static void drawLines(PDPageContentStream cs, List<List<String>> cells, PDFont font, float size, Color color, float width, float y, int offset, int count) throws IOException {
        cs.setFont(font, size);
        cs.setNonStrokingColor(color);
        for (int c = 0; c < cells.size(); c++) {
            for (int i = 0; i < count && offset + i < cells.get(c).size(); i++) {
                cs.beginText();
                cs.newLineAtOffset(MARGIN + c * width + 3, y - 11 - i * 11);
                cs.showText(cells.get(c).get(offset + i));
                cs.endText();
            }
        }
    }

    private static String sanitizePdfText(String text) {
        if (text == null) {
            return "";
        }
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFC)
                .replace('\t', ' ')
                .replace('\r', ' ')
                .replace('\n', ' ');
        StringBuilder sb = new StringBuilder(normalized.length());
        for (int i = 0; i < normalized.length(); i++) {
            char ch = normalized.charAt(i);
            if (ch >= 32 && ch <= 255) {
                sb.append(ch);
            } else {
                sb.append(' ');
            }
        }
        return sb.toString();
    }

    private static void ensureParent(File file) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }
}
