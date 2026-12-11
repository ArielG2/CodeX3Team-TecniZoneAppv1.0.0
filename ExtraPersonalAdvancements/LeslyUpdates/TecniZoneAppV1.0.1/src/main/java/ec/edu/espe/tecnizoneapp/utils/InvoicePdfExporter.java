package ec.edu.espe.tecnizoneapp.utils;

import ec.edu.espe.tecnizoneapp.controller.CostCalculator;

import ec.edu.espe.tecnizoneapp.model.InvoiceLine;
import ec.edu.espe.tecnizoneapp.model.InvoicePrintData;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/**
 *
 * @author Stalyn Guerrer, CodeX3Team, @ESPE
 */
public final class InvoicePdfExporter {

    // ==================== COMPANY DATA ====================

    private static final String COMPANY_NAME = "TECNIZONE EC";
    private static final String OWNER_NAME = "David Oquendo";
    private static final String COMPANY_ADDRESS_LINE_1 =
            "Sangolquí, Urbanización Los Ángeles,";
    private static final String COMPANY_ADDRESS_LINE_2 =
            "calle Cuenca y Ambato";
    private static final String COMPANY_PHONE = "0995045090";

    // ==================== PAGE LAYOUT ====================

    private static final float LEFT = 50f;
    private static final float RIGHT = 545f;

    private static final float LOGO_HEIGHT = 45f;
    private static final float LOGO_BOTTOM = 752f;
    private static final float LOGO_CENTER_X = RIGHT - 50f;
    private static final float COMPANY_NAME_Y = 736f;

    private static final float DATA_BLOCK_Y = 680f;
    private static final float DATE_Y = 588f;
    private static final float TABLE_TOP = 568f;
    private static final float ROW_HEIGHT = 22f;
    private static final float LINE_SPACING = 13f;
    private static final float TOTALS_SPACING = 18f;
    private static final float CELL_PADDING = 4f;

    private static final float SIGNATURE_Y = 160f;
    private static final float SIGNATURE_LEFT = 340f;
    private static final float SIGNATURE_RIGHT = 525f;

    private static final Column PART_COLUMN =
            new Column("Repuesto", LEFT, 230f);
    private static final Column QUANTITY_COLUMN =
            new Column("Cantidad", 284f, 82f);
    private static final Column UNIT_PRICE_COLUMN =
            new Column("Precio unitario", 370f, 90f);
    private static final Column TOTAL_COLUMN =
            new Column("Total", 464f, RIGHT - 464f);

    private static final Column[] COLUMNS = {
        PART_COLUMN, QUANTITY_COLUMN, UNIT_PRICE_COLUMN, TOTAL_COLUMN
    };

    // ==================== STYLE ====================

    private static final PDFont REGULAR = PDType1Font.HELVETICA;
    private static final PDFont BOLD = PDType1Font.HELVETICA_BOLD;

    private static final float TITLE_SIZE = 11f;
    private static final float TEXT_SIZE = 9.5f;
    private static final float TABLE_SIZE = 10f;
    private static final float TOTAL_SIZE = 12f;

    private static final Color HEADER_COLOR = new Color(27, 54, 93);
    private static final Color LINE_COLOR = new Color(60, 60, 60);

    private static final String DATE_PATTERN = "dd/MM/yyyy";
    private static final String ELLIPSIS = "...";

    private final PDDocument document;
    private final PDPageContentStream content;
    private final InvoicePrintData invoice;

    private InvoicePdfExporter(
            PDDocument document,
            PDPageContentStream content,
            InvoicePrintData invoice) {

        this.document = document;
        this.content = content;
        this.invoice = invoice;
    }

    public static void export(InvoicePrintData invoice, File file)
            throws IOException {

        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage(PDRectangle.A4);

            document.addPage(page);

            try (PDPageContentStream content =
                    new PDPageContentStream(document, page)) {

                new InvoicePdfExporter(document, content, invoice)
                        .drawInvoice();
            }

            document.save(file);
        }
    }

    private void drawInvoice() throws IOException {

        drawLogo();
        drawClientData();
        drawCompanyData();
        drawInvoiceHeading();

        float tableBottom = drawTable();

        drawTotals(tableBottom);
        drawSignature();
    }

    // ==================== SECTIONS ====================

    private void drawLogo() throws IOException {

        BufferedImage logo = BrandLogo.createImage();

        PDImageXObject image =
                LosslessFactory.createFromImage(document, logo);

        float width = LOGO_HEIGHT * logo.getWidth() / logo.getHeight();

        content.drawImage(image,
                LOGO_CENTER_X - width / 2, LOGO_BOTTOM,
                width, LOGO_HEIGHT);

        drawCentered(COMPANY_NAME, BOLD, TOTAL_SIZE,
                LOGO_CENTER_X, COMPANY_NAME_Y);
    }

    private void drawClientData() throws IOException {

        float y = DATA_BLOCK_Y;

        drawText("DATOS DEL CLIENTE", BOLD, TITLE_SIZE, LEFT, y);
        drawText("Nombre: " + invoice.clientName(),
                REGULAR, TEXT_SIZE, LEFT, y -= LINE_SPACING + 3);
        drawText("Teléfono: " + invoice.clientPhone(),
                REGULAR, TEXT_SIZE, LEFT, y - LINE_SPACING);
    }

    private void drawCompanyData() throws IOException {

        String[] lines = {
            "Nombre: " + OWNER_NAME,
            "Dirección: " + COMPANY_ADDRESS_LINE_1,
            COMPANY_ADDRESS_LINE_2,
            "Teléfono: " + COMPANY_PHONE
        };

        float y = DATA_BLOCK_Y;

        drawRightAligned("DATOS DE LA EMPRESA", BOLD, TITLE_SIZE, RIGHT, y);

        y -= 3;

        for (String line : lines) {

            drawRightAligned(line, REGULAR, TEXT_SIZE,
                    RIGHT, y -= LINE_SPACING);
        }
    }

    private void drawInvoiceHeading() throws IOException {

        String date = new SimpleDateFormat(DATE_PATTERN)
                .format(invoice.issueDate());

        drawText("Fecha: " + date, BOLD, TITLE_SIZE, LEFT, DATE_Y);

        drawRightAligned("Factura No. " + invoice.invoiceNumber(),
                BOLD, TITLE_SIZE, RIGHT, DATE_Y);
    }

    /** Draws the header and one row per line; returns the table bottom. */
    private float drawTable() throws IOException {

        drawTableHeader();

        float rowTop = TABLE_TOP - ROW_HEIGHT;

        for (InvoiceLine line : invoice.lines()) {

            drawTableRow(line, rowTop);

            rowTop -= ROW_HEIGHT;
        }

        return rowTop;
    }

    private void drawTableHeader() throws IOException {

        float bottom = TABLE_TOP - ROW_HEIGHT;

        for (Column column : COLUMNS) {

            fillRectangle(column.x(), bottom,
                    column.width(), ROW_HEIGHT, HEADER_COLOR);
        }

        content.setNonStrokingColor(Color.WHITE);

        for (Column column : COLUMNS) {

            drawCentered(column.title(), REGULAR, TABLE_SIZE,
                    column.center(), textBaseline(bottom));
        }

        content.setNonStrokingColor(Color.BLACK);
    }

    private void drawTableRow(InvoiceLine line, float rowTop)
            throws IOException {

        float baseline = textBaseline(rowTop - ROW_HEIGHT);

        String description = fitText(line.description(), REGULAR,
                TABLE_SIZE, PART_COLUMN.width() - 2 * CELL_PADDING);

        drawText(description, REGULAR, TABLE_SIZE,
                PART_COLUMN.x() + CELL_PADDING, baseline);

        drawCentered(String.valueOf(line.quantity()), REGULAR,
                TABLE_SIZE, QUANTITY_COLUMN.center(), baseline);

        drawCentered(money(line.unitPrice()), REGULAR,
                TABLE_SIZE, UNIT_PRICE_COLUMN.center(), baseline);

        drawCentered(money(line.total()), REGULAR,
                TABLE_SIZE, TOTAL_COLUMN.center(), baseline);

        drawHorizontalLine(rowTop - ROW_HEIGHT);
    }

    private void drawTotals(float tableBottom) throws IOException {

        float y = tableBottom - TOTALS_SPACING;

        drawTotalRow("Subtotal", invoice.subtotal(), REGULAR,
                TABLE_SIZE, y);

        drawTotalRow("IVA " + percent(invoice.taxRate()),
                invoice.taxAmount(), REGULAR, TABLE_SIZE,
                y -= TOTALS_SPACING);

        drawTotalRow("Total", invoice.total(), BOLD, TOTAL_SIZE,
                y - TOTALS_SPACING - 2);
    }

    private void drawTotalRow(
            String label,
            BigDecimal amount,
            PDFont font,
            float size,
            float y) throws IOException {

        drawCentered(label, font, size, UNIT_PRICE_COLUMN.center(), y);
        drawCentered(money(amount), font, size, TOTAL_COLUMN.center(), y);
    }

    private void drawSignature() throws IOException {

        content.setStrokingColor(Color.BLACK);
        content.setLineWidth(0.8f);
        content.moveTo(SIGNATURE_LEFT, SIGNATURE_Y);
        content.lineTo(SIGNATURE_RIGHT, SIGNATURE_Y);
        content.stroke();

        drawCentered(OWNER_NAME, BOLD, TITLE_SIZE,
                (SIGNATURE_LEFT + SIGNATURE_RIGHT) / 2,
                SIGNATURE_Y - 16);
    }

    // ==================== DRAWING HELPERS ====================

    private void drawText(
            String text, PDFont font, float size, float x, float y)
            throws IOException {

        content.beginText();
        content.setFont(font, size);
        content.newLineAtOffset(x, y);
        content.showText(text);
        content.endText();
    }

    private void drawRightAligned(
            String text, PDFont font, float size, float right, float y)
            throws IOException {

        drawText(text, font, size, right - textWidth(text, font, size), y);
    }

    private void drawCentered(
            String text, PDFont font, float size, float center, float y)
            throws IOException {

        drawText(text, font, size,
                center - textWidth(text, font, size) / 2, y);
    }

    private void fillRectangle(
            float x, float y, float width, float height, Color color)
            throws IOException {

        content.setNonStrokingColor(color);
        content.addRect(x, y, width, height);
        content.fill();
    }

    private void drawHorizontalLine(float y) throws IOException {

        content.setStrokingColor(LINE_COLOR);
        content.setLineWidth(0.6f);
        content.moveTo(LEFT, y);
        content.lineTo(RIGHT, y);
        content.stroke();
    }

    private static float textBaseline(float cellBottom) {

        return cellBottom + ROW_HEIGHT / 2 - TABLE_SIZE / 3;
    }

    private static float textWidth(String text, PDFont font, float size)
            throws IOException {

        return font.getStringWidth(text) / 1000 * size;
    }

    /** Shortens the text with "..." so it fits inside its column. */
    private static String fitText(
            String text, PDFont font, float size, float maxWidth)
            throws IOException {

        if (textWidth(text, font, size) <= maxWidth) {

            return text;
        }

        String shortened = text;

        while (!shortened.isEmpty()
                && textWidth(shortened + ELLIPSIS, font, size) > maxWidth) {

            shortened = shortened.substring(0, shortened.length() - 1);
        }

        return shortened + ELLIPSIS;
    }

    private static String money(BigDecimal amount) {

        return CostCalculator.format(amount);
    }

    private static String percent(BigDecimal rate) {

        return rate.stripTrailingZeros().toPlainString() + " %";
    }

    private record Column(String title, float x, float width) {

        float center() {

            return x + width / 2;
        }
    }
}
