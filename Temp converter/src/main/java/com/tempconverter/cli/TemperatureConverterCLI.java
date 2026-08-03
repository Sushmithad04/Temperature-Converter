package com.tempconverter.cli;

import com.tempconverter.model.ConversionRecord;
import com.tempconverter.model.TemperatureUnit;
import com.tempconverter.service.TemperatureConverterService;

import java.util.List;
import java.util.Scanner;

/**
 * Interactive Command Line Interface for the Temperature Converter Platform.
 */
public class TemperatureConverterCLI {

    private final TemperatureConverterService service;
    private final Scanner scanner;

    public TemperatureConverterCLI(TemperatureConverterService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        printHeader();
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Select an option (1-6): ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> performConversion();
                case "2" -> performQuickPresets();
                case "3" -> viewHistory();
                case "4" -> clearHistory();
                case "5" -> printUnitInfo();
                case "6" -> {
                    System.out.println("\nThank you for using Temperature Converter Platform! Goodbye.\n");
                    running = false;
                }
                default -> System.out.println("\n[!] Invalid choice. Please select 1-6.\n");
            }
        }
    }

    private void printHeader() {
        System.out.println("==================================================");
        System.out.println("   THERMO-CONVERT: JAVA TEMPERATURE PLATFORM");
        System.out.println("==================================================");
    }

    private void printMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Convert Temperature (Custom Input)");
        System.out.println("2. Run Quick Presets (Boiling, Freezing, Body Temp)");
        System.out.println("3. View Conversion History");
        System.out.println("4. Clear Conversion History");
        System.out.println("5. Unit Information & Absolute Zero Reference");
        System.out.println("6. Exit Platform");
    }

    private void performConversion() {
        System.out.println("\n--- CUSTOM CONVERSION ---");
        
        TemperatureUnit sourceUnit = selectUnit("Select SOURCE unit:");
        if (sourceUnit == null) return;

        TemperatureUnit targetUnit = selectUnit("Select TARGET unit:");
        if (targetUnit == null) return;

        System.out.printf("Enter temperature value in %s: ", sourceUnit.getSymbol());
        String inputStr = scanner.nextLine().trim();

        try {
            double value = Double.parseDouble(inputStr);
            double result = service.convert(value, sourceUnit, targetUnit);

            System.out.println("\n--------------------------------------------------");
            System.out.printf(" RESULT: %.2f %s = %.2f %s\n", value, sourceUnit.getSymbol(), result, targetUnit.getSymbol());
            System.out.printf(" FORMULA: %s\n", service.getFormulaString(sourceUnit, targetUnit));
            System.out.println("--------------------------------------------------");

        } catch (NumberFormatException e) {
            System.out.println("\n[ERROR] Invalid numeric input! Please enter a valid number (e.g. 98.6 or -15.5).");
        } catch (IllegalArgumentException e) {
            System.out.printf("\n[ERROR] %s\n", e.getMessage());
        }
    }

    private TemperatureUnit selectUnit(String prompt) {
        System.out.println(prompt);
        System.out.println("1. Celsius (°C)");
        System.out.println("2. Fahrenheit (°F)");
        System.out.println("3. Kelvin (K)");
        System.out.println("4. Rankine (°R)");
        System.out.print("Choice: ");

        String input = scanner.nextLine().trim();
        return switch (input) {
            case "1" -> TemperatureUnit.CELSIUS;
            case "2" -> TemperatureUnit.FAHRENHEIT;
            case "3" -> TemperatureUnit.KELVIN;
            case "4" -> TemperatureUnit.RANKINE;
            default -> {
                System.out.println("[!] Invalid unit selected.");
                yield null;
            }
        };
    }

    private void performQuickPresets() {
        System.out.println("\n--- QUICK PRESETS DEMO ---");
        double[][] presets = {
                {0.0, 1.0, 2.0},    // 0°C -> °F
                {100.0, 1.0, 2.0},  // 100°C -> °F
                {37.0, 1.0, 2.0},   // 37°C -> °F
                {-40.0, 1.0, 2.0},  // -40°C -> °F
                {98.6, 2.0, 1.0}    // 98.6°F -> °C
        };

        String[] titles = {
                "Water Freezing Point (0°C)",
                "Water Boiling Point (100°C)",
                "Human Body Temperature (37°C)",
                "Equivalence Point (-40°C = -40°F)",
                "Standard Body Temperature (98.6°F)"
        };

        for (int i = 0; i < presets.length; i++) {
            double val = presets[i][0];
            TemperatureUnit src = (presets[i][1] == 1.0) ? TemperatureUnit.CELSIUS : TemperatureUnit.FAHRENHEIT;
            TemperatureUnit tgt = (presets[i][2] == 1.0) ? TemperatureUnit.CELSIUS : TemperatureUnit.FAHRENHEIT;

            double res = service.convert(val, src, tgt);
            System.out.printf("  %-35s : %.1f %s => %.1f %s\n", titles[i], val, src.getSymbol(), res, tgt.getSymbol());
        }
    }

    private void viewHistory() {
        System.out.println("\n--- CONVERSION HISTORY ---");
        List<ConversionRecord> records = service.getHistory();

        if (records.isEmpty()) {
            System.out.println("No conversion history recorded yet.");
            return;
        }

        System.out.printf("%-20s | %-12s | %-12s | %s\n", "Timestamp", "Input", "Result", "Formula");
        System.out.println("------------------------------------------------------------------");
        for (ConversionRecord record : records) {
            System.out.printf("%-20s | %8.2f %-3s | %8.2f %-3s | %s\n",
                    record.getFormattedTimestamp(),
                    record.inputValue(), record.sourceUnit().getSymbol(),
                    record.resultValue(), record.targetUnit().getSymbol(),
                    record.formulaUsed());
        }
    }

    private void clearHistory() {
        service.clearHistory();
        System.out.println("\n[✓] Conversion history has been cleared.");
    }

    private void printUnitInfo() {
        System.out.println("\n--- TEMPERATURE UNITS REFERENCE ---");
        for (TemperatureUnit unit : TemperatureUnit.values()) {
            System.out.printf(" • %-12s (%s) : Absolute Zero = %.2f %s\n",
                    unit.getDisplayName(), unit.getSymbol(), unit.getAbsoluteZero(), unit.getSymbol());
        }
    }
}
