package com.tempconverter.service;

import com.tempconverter.model.TemperatureUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class TemperatureConverterServiceTest {

    private TemperatureConverterService service;
    private static final double EPSILON = 0.0001;

    @BeforeEach
    void setUp() {
        service = new TemperatureConverterService();
    }

    @Test
    @DisplayName("Celsius to Fahrenheit conversion: 0°C -> 32°F")
    void testCelsiusToFahrenheitFreezing() {
        double result = service.convert(0.0, TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT);
        assertEquals(32.0, result, EPSILON);
    }

    @Test
    @DisplayName("Celsius to Fahrenheit conversion: 100°C -> 212°F")
    void testCelsiusToFahrenheitBoiling() {
        double result = service.convert(100.0, TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT);
        assertEquals(212.0, result, EPSILON);
    }

    @Test
    @DisplayName("Celsius to Fahrenheit conversion: -40°C -> -40°F (Equivalence Point)")
    void testCelsiusToFahrenheitEquivalence() {
        double result = service.convert(-40.0, TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT);
        assertEquals(-40.0, result, EPSILON);
    }

    @Test
    @DisplayName("Celsius to Fahrenheit conversion: 37°C -> 98.6°F (Body Temp)")
    void testCelsiusToFahrenheitBodyTemp() {
        double result = service.convert(37.0, TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT);
        assertEquals(98.6, result, EPSILON);
    }

    @Test
    @DisplayName("Fahrenheit to Celsius conversion: 32°F -> 0°C")
    void testFahrenheitToCelsiusFreezing() {
        double result = service.convert(32.0, TemperatureUnit.FAHRENHEIT, TemperatureUnit.CELSIUS);
        assertEquals(0.0, result, EPSILON);
    }

    @Test
    @DisplayName("Fahrenheit to Celsius conversion: 212°F -> 100°C")
    void testFahrenheitToCelsiusBoiling() {
        double result = service.convert(212.0, TemperatureUnit.FAHRENHEIT, TemperatureUnit.CELSIUS);
        assertEquals(100.0, result, EPSILON);
    }

    @Test
    @DisplayName("Fahrenheit to Celsius conversion: 98.6°F -> 37°C")
    void testFahrenheitToCelsiusBodyTemp() {
        double result = service.convert(98.6, TemperatureUnit.FAHRENHEIT, TemperatureUnit.CELSIUS);
        assertEquals(37.0, result, EPSILON);
    }

    @ParameterizedTest(name = "Convert {0} °C -> {1} K")
    @CsvSource({
            "0.0, 273.15",
            "100.0, 373.15",
            "-273.15, 0.0"
    })
    void testCelsiusToKelvin(double inputCelsius, double expectedKelvin) {
        double result = service.convert(inputCelsius, TemperatureUnit.CELSIUS, TemperatureUnit.KELVIN);
        assertEquals(expectedKelvin, result, EPSILON);
    }

    @Test
    @DisplayName("Same unit conversion returns input value")
    void testSameUnitConversion() {
        double result = service.convert(72.5, TemperatureUnit.FAHRENHEIT, TemperatureUnit.FAHRENHEIT);
        assertEquals(72.5, result, EPSILON);
    }

    @Test
    @DisplayName("Below Absolute Zero in Celsius throws IllegalArgumentException")
    void testBelowAbsoluteZeroCelsius() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                service.convert(-300.0, TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT));
        assertTrue(exception.getMessage().contains("below Absolute Zero"));
    }

    @Test
    @DisplayName("Below Absolute Zero in Fahrenheit throws IllegalArgumentException")
    void testBelowAbsoluteZeroFahrenheit() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                service.convert(-500.0, TemperatureUnit.FAHRENHEIT, TemperatureUnit.CELSIUS));
        assertTrue(exception.getMessage().contains("below Absolute Zero"));
    }

    @Test
    @DisplayName("History records conversions accurately")
    void testHistoryRecording() {
        assertEquals(0, service.getHistory().size());

        service.convert(100.0, TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT);
        service.convert(32.0, TemperatureUnit.FAHRENHEIT, TemperatureUnit.CELSIUS);

        assertEquals(2, service.getHistory().size());

        var firstRecord = service.getHistory().get(0);
        assertEquals(100.0, firstRecord.inputValue());
        assertEquals(212.0, firstRecord.resultValue());

        service.clearHistory();
        assertEquals(0, service.getHistory().size());
    }
}
