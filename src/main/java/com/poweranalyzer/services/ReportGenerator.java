// File: src/main/java/com/poweranalyzer/services/ReportGenerator.java
package com.poweranalyzer.services;

import com.poweranalyzer.models.Appliance; // Corrected import path
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Handles the generation and export of the power usage report.
 * This service class is responsible for formatting and saving the report data.
 */
public class ReportGenerator {

    /**
     * Generates a formatted report string for display in the terminal or GUI text area.
     *
     * @param appliances The list of Appliance objects.
     * @param costPerKWh The cost per kWh to use for calculations.
     * @return A formatted string representing the power usage report.
     */
    public static String generateReportContent(List<Appliance> appliances, double costPerKWh) {
        StringBuilder report = new StringBuilder();
        report.append("\n--- Intelligent Power Usage Analyzer Report ---\n");
        report.append(String.format("Cost per kWh: ₹%.2f\n\n", costPerKWh));

        // Table Header
        report.append(String.format("%-20s %-10s %-10s %-15s %-15s %-15s %-15s %-15s %-15s\n",
                "Appliance", "Power(W)", "Usage(H/D)", "Daily(kWh)", "Daily(₹)", "Monthly(kWh)", "Monthly(₹)", "Yearly(kWh)", "Yearly(₹)"));
        report.append("--------------------------------------------------------------------------------------------------------------------------------------------------\n");

        double totalDailyKWh = 0;
        double totalDailyCost = 0;
        double totalMonthlyKWh = 0;
        double totalMonthlyCost = 0;
        double totalYearlyKWh = 0;
        double totalYearlyCost = 0;

        for (Appliance app : appliances) {
            double dailyKWh = PowerCalculator.calculateDailyEnergyUseKWh(app);
            double dailyCost = PowerCalculator.calculateDailyCost(dailyKWh, costPerKWh);
            double monthlyKWh = PowerCalculator.calculateMonthlyConsumptionKWh(dailyKWh);
            double monthlyCost = PowerCalculator.calculateMonthlyCost(monthlyKWh, costPerKWh);
            double yearlyKWh = PowerCalculator.calculateYearlyConsumptionKWh(dailyKWh);
            double yearlyCost = PowerCalculator.calculateYearlyCost(yearlyKWh, costPerKWh);

            report.append(String.format("%-20s %-10.0f %-10.1f %-15.2f %-15.2f %-15.2f %-15.2f %-15.2f %-15.2f\n",
                    app.getName(),
                    app.getPowerRatingWatts(),
                    app.getDailyUsageHours(),
                    dailyKWh,
                    dailyCost,
                    monthlyKWh,
                    monthlyCost,
                    yearlyKWh,
                    yearlyCost));

            totalDailyKWh += dailyKWh;
            totalDailyCost += dailyCost;
            totalMonthlyKWh += monthlyKWh;
            totalMonthlyCost += monthlyCost;
            totalYearlyKWh += yearlyKWh;
            totalYearlyCost += yearlyCost;
        }

        report.append("--------------------------------------------------------------------------------------------------------------------------------------------------\n");
        report.append(String.format("%-20s %-10s %-10s %-15.2f %-15.2f %-15.2f %-15.2f %-15.2f %-15.2f\n",
                "TOTAL", "", "", // Empty strings for Power(W) and Usage(H/D) columns for total row
                totalDailyKWh,
                totalDailyCost,
                totalMonthlyKWh,
                totalMonthlyCost,
                totalYearlyKWh,
                totalYearlyCost));
        report.append("--------------------------------------------------------------------------------------------------------------------------------------------------\n");
        report.append("\n--- End of Report ---\n");

        return report.toString();
    }

    /**
     * Exports the power usage report to a text file.
     *
     * @param appliances The list of Appliance objects.
     * @param costPerKWh The cost per kWh to use for calculations.
     * @param filename The name of the file to save the report to.
     */
    public static void exportTextReport(List<Appliance> appliances, double costPerKWh, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.print(generateReportContent(appliances, costPerKWh)); // Reuse the report content generation
            System.out.println("\nReport successfully exported to: " + filename);
        } catch (IOException e) {
            System.err.println("Error exporting report to file: " + e.getMessage());
        }
    }
}
