package com.tempconverter.service;

import com.tempconverter.model.ConversionRecord;
import com.tempconverter.model.TemperatureUnit;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Service encapsulating temperature conversion logic, physical boundary validations,
 * formula generation, and conversion history maintenance.
 */
public class TemperatureConverterService {

    private final List<ConversionRecord> history = new ArrayList<>();

    /**
     * Converts a value from sourceUnit to targetUnit.
     *
     * @param inputValue Value to convert
     * @param sourceUnit Source temperature unit
     * @param targetUnit Target temperature unit
     * @return Converted double value
     * @throws IllegalArgumentException if the input is below Absolute Zero for the source unit
     */
    public double convert(double inputValue, TemperatureUnit sourceUnit, TemperatureUnit targetUnit) {
        if (sourceUnit == null || targetUnit == null) {
            throw new IllegalArgumentException("Source and target units must not be null.");
        }

        // Validate physical limit (Absolute Zero)
        if (inputValue < sourceUnit.getAbsoluteZero()) {
            throw new IllegalArgumentException(String.format(
                    "Invalid Temperature: %.2f %s is below Absolute Zero (%.2f %s).",
                    inputValue, sourceUnit.getSymbol(), sourceUnit.getAbsoluteZero(), sourceUnit.getSymbol()
            ));
        }

        double converted = sourceUnit.convertTo(inputValue, targetUnit);

        // Record history
        String formula = getFormulaString(sourceUnit, targetUnit);
        ConversionRecord record = new ConversionRecord(
                inputValue, sourceUnit, converted, targetUnit, formula, LocalDateTime.now()
        );
        history.add(record);

        return converted;
    }

    /**
     * Generates a user-friendly string explanation of the mathematical formula applied.
     */
    public String getFormulaString(TemperatureUnit from, TemperatureUnit to) {
        if (from == to) {
            return "No conversion needed (identical units)";
        }
        if (from == TemperatureUnit.CELSIUS && to == TemperatureUnit.FAHRENHEIT) {
            return "°F = (°C × 9/5) + 32";
        }
        if (from == TemperatureUnit.FAHRENHEIT && to == TemperatureUnit.CELSIUS) {
            return "°C = (°F - 32) × 5/9";
        }
        if (from == TemperatureUnit.CELSIUS && to == TemperatureUnit.KELVIN) {
            return "K = °C + 273.15";
        }
        if (from == TemperatureUnit.KELVIN && to == TemperatureUnit.CELSIUS) {
            return "°C = K - 273.15";
        }
        if (from == TemperatureUnit.FAHRENHEIT && to == TemperatureUnit.KELVIN) {
            return "K = ((°F - 32) × 5/9) + 273.15";
        }
        if (from == TemperatureUnit.KELVIN && to == TemperatureUnit.FAHRENHEIT) {
            return "°F = ((K - 273.15) × 9/5) + 32";
        }
        return String.format("Converted via baseline: %s → Celsius → %s", from.getDisplayName(), to.getDisplayName());
    }

    /**
     * Returns an unmodifiable view of conversion history.
     */
    public List<ConversionRecord> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Clears conversion history.
     */
    public void clearHistory() {
        history.clear();
    }
}
