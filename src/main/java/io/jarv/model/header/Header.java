package io.jarv.model.header;

import java.util.Objects;
import java.util.function.Function;

import org.apache.poi.ss.usermodel.HorizontalAlignment;

import io.jarv.model.renderer.StyleType;
import lombok.Builder;

@Builder
public record Header<T>(
    String headerName, 
    HorizontalAlignment alignment, 
    Integer indentation,
    Function<T, String> cellValueMapper,
    Function<T, String> cellUrlMapper,
    StyleType styleType
) {
    
    // Compact constructor to provide sensible defaults when not explicitly set
    public Header {
        alignment = Objects.requireNonNullElse(alignment, HorizontalAlignment.LEFT);
        indentation = Objects.requireNonNullElse(indentation, 0);
        styleType = Objects.requireNonNullElse(styleType, StyleType.TEXT);
    }

    // Clean static factory method for a standard text column
    public static <T> Header<T> of(String headerName, Function<T, String> cellValueMapper) {
        return of(headerName, cellValueMapper, StyleType.TEXT);
    }

    // Clean static factory method for a specific style column (DATE, BOOLEAN, etc)
    public static <T> Header<T> of(String headerName, Function<T, String> cellValueMapper, StyleType styleType) {
        return Header.<T>builder()
            .headerName(headerName)
            .cellValueMapper(cellValueMapper)
            .styleType(styleType)
            .build();
    }

    // Clean static factory method for a URL column
    public static <T> Header<T> url(String headerName, Function<T, String> cellValueMapper, Function<T, String> cellUrlMapper) {
        return Header.<T>builder()
            .headerName(headerName)
            .cellValueMapper(cellValueMapper)
            .cellUrlMapper(cellUrlMapper)
            .styleType(StyleType.URL)
            .build();
    }
}
