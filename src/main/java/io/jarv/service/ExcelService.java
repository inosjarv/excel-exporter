package io.jarv.service;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.WeakHashMap;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.AreaReference;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFTable;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTTable;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTTableColumn;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTTableColumns;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTTableStyleInfo;

import io.jarv.model.header.Header;

public class ExcelService {
    
    // Cache the hyperlink style per workbook to avoid creating duplicates (POI has a limit on cell styles)
    private static final Map<Workbook, CellStyle> HYPERLINK_STYLE_CACHE = new WeakHashMap<>();

    public static CellStyle getHyperlinkStyle(Workbook workbook) {
        return HYPERLINK_STYLE_CACHE.computeIfAbsent(workbook, wb -> {
            CellStyle style = wb.createCellStyle();
            Font font = wb.createFont();
            font.setUnderline(Font.U_SINGLE);
            font.setColor(IndexedColors.BLUE.getIndex());
            style.setFont(font);
            return style;
        });
    }

    public <T> Workbook generateExcel(List<T> data, List<Header<T>> headers) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Export");

        // Create header row
        Row headerRow = sheet.createRow(0);
        IntStream.range(0, headers.size()).forEach(i -> {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers.get(i).headerName());
        });

        // Fill data rows
        IntStream.range(0, data.size()).forEach(rowIndex -> {
            Row row = sheet.createRow(rowIndex + 1);
            T item = data.get(rowIndex);

            IntStream.range(0, headers.size()).forEach(colIndex -> {
                Header<T> header = headers.get(colIndex);
                Cell cell = row.createCell(colIndex);

                String dataStr = header.cellValueMapper() != null ? header.cellValueMapper().apply(item) : "";
                String urlStr = header.cellUrlMapper() != null ? header.cellUrlMapper().apply(item) : "";

                header.styleType().getCellRenderer().render(dataStr, urlStr, cell, workbook);
            });
        });

        // Apply Native Excel Table Styling
        if (!data.isEmpty() && !headers.isEmpty()) {
            XSSFSheet xssfSheet = (XSSFSheet) sheet;
            AreaReference reference = new AreaReference(
                    new CellReference(0, 0),
                    new CellReference(data.size(), headers.size() - 1),
                    workbook.getSpreadsheetVersion()
            );
            XSSFTable table = xssfSheet.createTable(reference);
            table.setName("ExportData");
            table.setDisplayName("ExportData");

            CTTable ctTable = table.getCTTable();
            CTTableColumns columns = ctTable.addNewTableColumns();
            columns.setCount(headers.size());
            for (int i = 0; i < headers.size(); i++) {
                CTTableColumn column = columns.addNewTableColumn();
                column.setId(i + 1);
                column.setName(headers.get(i).headerName());
            }

            CTTableStyleInfo styleInfo = ctTable.addNewTableStyleInfo();
            styleInfo.setName("TableStyleMedium2");
            styleInfo.setShowRowStripes(true);
            styleInfo.setShowColumnStripes(false);
        }

        // Auto-size columns to fit the content cleanly
        IntStream.range(0, headers.size()).forEach(sheet::autoSizeColumn);

        return workbook;
    }

}
