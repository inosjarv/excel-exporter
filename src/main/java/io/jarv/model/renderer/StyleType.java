package io.jarv.model.renderer;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Hyperlink;

import io.jarv.service.ExcelService;
import io.jarv.util.Utils;

public enum StyleType {
    TEXT((data, url, cell, workbook) -> {
        if (Utils.isNullOrEmpty(data)) return;
        cell.setCellValue(data);
    }),
    DATE((data, url, cell, workbook) -> {
        if (Utils.isNullOrEmpty(data)) return;
        cell.setCellValue(LocalDate.parse(data, DateTimeFormatter.ISO_DATE));
    }),
    DATETIME((data, url, cell, workbook) -> {
        if (Utils.isNullOrEmpty(data)) return;
        cell.setCellValue(Date.from(Instant.parse(data)));
    }),
    URL((data, url, cell, workbook) -> {
        if (Utils.isNullOrEmpty(data)) return;
        cell.setCellValue(data);
        String targetUrl = Utils.isPresent(url) ? url : data;
        if (Utils.isNullOrEmpty(targetUrl) || workbook == null) return;

        CreationHelper createHelper = workbook.getCreationHelper();
        Hyperlink link = createHelper.createHyperlink(HyperlinkType.URL);
        link.setAddress(targetUrl);
        cell.setHyperlink(link);
        cell.setCellStyle(ExcelService.getHyperlinkStyle(workbook));
    }),
    BOOLEAN((data, url, cell, workbook) -> {
        if (Utils.isNullOrEmpty(data)) return;
        cell.setCellValue(Boolean.parseBoolean(data));
    }),
    NUMBER((data, url, cell, workbook) -> {
        if (Utils.isNullOrEmpty(data)) return;
        cell.setCellValue(Double.parseDouble(data));
    });

    private final CellRenderer cellRenderer;

    StyleType(CellRenderer cellRenderer) {
        this.cellRenderer = cellRenderer;
    }

    public CellRenderer getCellRenderer() {
        return cellRenderer;
    }
}
