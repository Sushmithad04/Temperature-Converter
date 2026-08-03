package com.tempconverter.model;

/**
 * Enum representing supported temperature measurement units
 * and their mathematical baseline conversions.
 */
public enum TemperatureUnit {
    CELSIUS("Celsius", "°C", -273.15),
    FAHRENHEIT("Fahrenheit", "°F", -459.67),
    KELVIN("Kelvin", "K", 0.0),
    RANKINE("Rankine", "°R", 0.0);

    private final String displayName;
    private final String symbol;
    private final double absoluteZero;

    TemperatureUnit(String displayName, String symbol, double absoluteZero) {
        this.displayName = displayName;
        this.symbol = symbol;
        this.absoluteZero = absoluteZero;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getAbsoluteZero() {
        return absoluteZero;
    }

    /**
     * Converts a given value in this unit to Celsius.
     */
    public double toCelsius(double val) {
        return switch (this) {
            case CELSIUS -> val;
            case FAHRENHEIT -> (val - 32.0) * 5.0 / 9.0;
            case KELVIN -> val - 273.15;
            case RANKINE -> (val - 491.67) * 5.0 / 9.0;
        };
    }

    /**
     * Converts a given value in Celsius to this target unit.
     */
    public double fromCelsius(double celsiusVal) {
        return switch (this) {
            case CELSIUS -> celsiusVal;
            case FAHRENHEIT -> (celsiusVal * 9.0 / 5.0) + 32.0;
            case KELVIN -> celsiusVal + 273.15;
            case RANKINE -> (celsiusVal + 273.15) * 9.0 / 5.0;
        };
    }

    /**
     * Direct conversion from this unit to another target unit.
     */
    public double convertTo(double val, TemperatureUnit targetUnit) {
        if (this == targetUnit) {
            return val;
        }
        double celsius = this.toCelsius(val);
        return targetUnit.fromCelsius(celsius);
    }

    @Override
    public String toString() {
        return displayName + " (" + symbol + ")";
    }
}
