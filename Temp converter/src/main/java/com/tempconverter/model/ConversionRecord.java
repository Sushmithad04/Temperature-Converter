package com.tempconverter.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Model capturing the detailed context of a temperature conversion operation.
 */
public record ConversionRecord(
        double inputValue,
        TemperatureUnit sourceUnit,
        double resultValue,
        TemperatureUnit targetUnit,
        String formulaUsed,
        LocalDateTime timestamp
) {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String getFormattedTimestamp() {
        return timestamp.format(FORMATTER);
    }

    public String getFormattedResult() {
        return String.format("%.2f %s = %.2f %s", inputValue, sourceUnit.getSymbol(), resultValue, targetUnit.getSymbol());
    }

    @Override
    public String toString() {
        return String.format("[%s] %.2f %s -> %.2f %s (%s)",
                getFormattedTimestamp(), inputValue, sourceUnit.getSymbol(), resultValue, targetUnit.getSymbol(), formulaUsed);
    }
}
