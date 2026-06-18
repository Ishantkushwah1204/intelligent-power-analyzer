// File: src/main/java/com/poweranalyzer/services/PowerCalculator.java
package com.poweranalyzer.services;

import com.poweranalyzer.models.Appliance;

/**
 * Provides static utility methods for calculating energy consumption and cost for appliances.
 * This service class encapsulates the core calculation logic.
 */
public class PowerCalculator {

    // Constants for calculations
    private static final int DAYS_IN_MONTH = 30; // Average days in a month for estimation
    private static final int DAYS_IN_YEAR = 365; // Days in a year for estimation
    public static final double DEFAULT_COST_PER_KWH = 6.5; // Default cost in ₹ per kWh

    /**
     * Calculates the daily energy use of an appliance in kilowatt-hours (kWh).
     * Formula: (Power Rating in Watts * Daily Usage in Hours) / 1000
     *
     * @param appliance The Appliance object for which to calculate daily energy use.
     * @return The daily energy consumption in kWh.
     */
    public static double calculateDailyEnergyUseKWh(Appliance appliance) {
        // Convert Watts to kW (divide by 1000)
        double powerRatingKW = appliance.getPowerRatingWatts() / 1000.0;
        return powerRatingKW * appliance.getDailyUsageHours();
    }

    /**
     * Calculates the monthly energy consumption of an appliance in kWh.
     * Formula: Daily Energy Use in kWh * Days in a Month
     *
     * @param dailyEnergyUseKWh The daily energy consumption in kWh.
     * @return The monthly energy consumption in kWh.
     */
    public static double calculateMonthlyConsumptionKWh(double dailyEnergyUseKWh) {
        return dailyEnergyUseKWh * DAYS_IN_MONTH;
    }

    /**
     * Calculates the yearly energy consumption of an appliance in kWh.
     * Formula: Daily Energy Use in kWh * Days in a Year
     *
     * @param dailyEnergyUseKWh The daily energy consumption in kWh.
     * @return The yearly energy consumption in kWh.
     */
    public static double calculateYearlyConsumptionKWh(double dailyEnergyUseKWh) {
        return dailyEnergyUseKWh * DAYS_IN_YEAR;
    }

    /**
     * Calculates the daily cost estimate for an appliance.
     * Formula: Daily Energy Use in kWh * Cost per kWh
     *
     * @param dailyEnergyUseKWh The daily energy consumption in kWh.
     * @param costPerKWh The cost per kilowatt-hour (₹/kWh).
     * @return The estimated daily cost in ₹.
     */
    public static double calculateDailyCost(double dailyEnergyUseKWh, double costPerKWh) {
        return dailyEnergyUseKWh * costPerKWh;
    }

    /**
     * Calculates the monthly cost estimate for an appliance.
     * Formula: Monthly Consumption in kWh * Cost per kWh
     *
     * @param monthlyConsumptionKWh The monthly energy consumption in kWh.
     * @param costPerKWh The cost per kilowatt-hour (₹/kWh).
     * @return The estimated monthly cost in ₹.
     */
    public static double calculateMonthlyCost(double monthlyConsumptionKWh, double costPerKWh) {
        return monthlyConsumptionKWh * costPerKWh;
    }

    /**
     * Calculates the yearly cost estimate for an appliance.
     * Formula: Yearly Consumption in kWh * Cost per kWh
     *
     * @param yearlyConsumptionKWh The yearly energy consumption in kWh.
     * @param costPerKWh The cost per kilowatt-hour (₹/kWh).
     * @return The estimated yearly cost in ₹.
     */
    public static double calculateYearlyCost(double yearlyConsumptionKWh, double costPerKWh) {
        return yearlyConsumptionKWh * costPerKWh;
    }
}
