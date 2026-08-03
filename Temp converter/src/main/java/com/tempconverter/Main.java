package com.tempconverter;

import com.tempconverter.cli.TemperatureConverterCLI;
import com.tempconverter.gui.TemperatureConverterGUI;
import com.tempconverter.service.TemperatureConverterService;

import javax.swing.*;
import java.awt.*;

/**
 * Main application launcher for the Temperature Converter Platform.
 */
public class Main {

    public static void main(String[] args) {
        TemperatureConverterService service = new TemperatureConverterService();

        boolean forceCli = false;
        boolean forceGui = false;

        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) {
                forceCli = true;
            } else if ("--gui".equalsIgnoreCase(arg) || "-g".equalsIgnoreCase(arg)) {
                forceGui = true;
            }
        }

        if (forceCli) {
            runCli(service);
        } else if (forceGui) {
            runGui(service);
        } else {
            // Default behavior: check graphics environment
            if (GraphicsEnvironment.isHeadless()) {
                System.out.println("[INFO] Headless environment detected. Launching CLI mode.");
                runCli(service);
            } else {
                runGui(service);
            }
        }
    }

    private static void runGui(TemperatureConverterService service) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            TemperatureConverterGUI gui = new TemperatureConverterGUI(service);
            gui.setVisible(true);
        });
    }

    private static void runCli(TemperatureConverterService service) {
        TemperatureConverterCLI cli = new TemperatureConverterCLI(service);
        cli.start();
    }
}
