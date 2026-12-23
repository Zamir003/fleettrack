package com.devlab.fleettrack.report;

import org.openpdf.text.Document;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PdfReport {

    // PDF-in standart şriftlərində "ə" yoxdur, ona görə öz şriftimiz istifadə olunur
    private static final BaseFont REGULAR = loadFont("NotoSans-Regular.ttf");
    private static final BaseFont BOLD = loadFont("NotoSans-Bold.ttf");

    private static final Font TITLE_FONT = new Font(BOLD, 18);
    private static final Font TEXT_FONT = new Font(REGULAR, 10);
    private static final Font HEADER_FONT = new Font(BOLD, 9);
    private static final Font CELL_FONT = new Font(REGULAR, 9);

    private static final Color HEADER_BACKGROUND = new Color(225, 225, 225);
    private static final float CELL_PADDING = 5;
    private static final float SPACING = 10;

    private static final ZoneId ZONE = ZoneId.of("Asia/Baku");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // PDF diskə yox, yaddaşa yazılır
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    // Üfüqi A4: çox sütunlu cədvəllər rahat yerləşsin
    private final Document document = new Document(PageSize.A4.rotate());

    public PdfReport(String title) {
        PdfWriter.getInstance(document, output);
        document.addTitle(title);
        document.open();

        document.add(new Paragraph(title, TITLE_FONT));
        addText("Generated at " + ZonedDateTime.now(ZONE).format(DATE_TIME_FORMAT));
    }

    public void addText(String text) {
        document.add(new Paragraph(text, TEXT_FONT));
    }

    public void addTable(List<String> headers, List<List<?>> rows) {
        if (rows.isEmpty()) {
            addText("No data");
            return;
        }

        PdfPTable table = new PdfPTable(headers.size());
        table.setWidthPercentage(100);
        table.setSpacingBefore(SPACING);
        table.setSpacingAfter(SPACING);
        table.setHeaderRows(1);

        for (String header : headers) {
            PdfPCell cell = createCell(header, HEADER_FONT);
            cell.setBackgroundColor(HEADER_BACKGROUND);
            table.addCell(cell);
        }
        for (List<?> row : rows) {
            for (Object value : row) {
                table.addCell(createCell(value == null ? "-" : value.toString(), CELL_FONT));
            }
        }
        document.add(table);
    }

    public byte[] toBytes() {
        document.close();
        return output.toByteArray();
    }

    private static PdfPCell createCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(CELL_PADDING);
        return cell;
    }

    private static BaseFont loadFont(String fileName) {
        try (InputStream input = PdfReport.class.getResourceAsStream("/fonts/" + fileName)) {
            if (input == null) {
                throw new IllegalStateException("Font not found: " + fileName);
            }
            return BaseFont.createFont(fileName, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, BaseFont.CACHED,
                    input.readAllBytes(), null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
