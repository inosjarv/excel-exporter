package io.jarv.model.renderer;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Workbook;

@FunctionalInterface
public interface CellRenderer {
    public void render(String data, String url, Cell cell, Workbook workbook);

    default void render(String data, Cell cell) {
        render(data, null, cell, null);
    }
}
