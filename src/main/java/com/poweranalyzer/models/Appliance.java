// File: src/main/java/com/poweranalyzer/models/Appliance.java
package com.poweranalyzer.models;

/**
 * Represents a single household appliance with its name, power rating, and daily usage hours.
 * This class is a model for appliance data, used throughout the application and for Firebase storage.
 */
public class Appliance {
    private String id; // Unique ID for Firebase document
    private String name;
    private double powerRatingWatts; // Power rating in Watts
    private double dailyUsageHours;  // Daily usage in hours

    /**
     * Default constructor for Firebase deserialization.
     */
    public Appliance() {
        // Default constructor required for calls to DataSnapshot.getValue(Appliance.class)
    }

    /**
     * Constructs a new Appliance object.
     *
     * @param name The name of the appliance (e.g., "Fridge", "AC").
     * @param powerRatingWatts The power consumption of the appliance in Watts.
     * @param dailyUsageHours The number of hours the appliance is used daily.
     */
    public Appliance(String name, double powerRatingWatts, double dailyUsageHours) {
        this.name = name;
        this.powerRatingWatts = powerRatingWatts;
        this.dailyUsageHours = dailyUsageHours;
        // ID will be set by Firestore when saving, or can be generated if needed before saving
    }

    /**
     * Constructs a new Appliance object with a specific ID.
     * Useful when retrieving data from Firebase where the ID is known.
     *
     * @param id The unique ID of the appliance (from Firebase).
     * @param name The name of the appliance.
     * @param powerRatingWatts The power consumption in Watts.
     * @param dailyUsageHours The daily usage in hours.
     */
    public Appliance(String id, String name, double powerRatingWatts, double dailyUsageHours) {
        this.id = id;
        this.name = name;
        this.powerRatingWatts = powerRatingWatts;
        this.dailyUsageHours = dailyUsageHours;
    }

    // --- Getters ---

    /**
     * Gets the unique ID of the appliance.
     * @return The appliance ID.
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the name of the appliance.
     * @return The appliance name.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the power rating of the appliance in Watts.
     * @return The power rating in Watts.
     */
    public double getPowerRatingWatts() {
        return powerRatingWatts;
    }

    /**
     * Gets the daily usage hours of the appliance.
     * @return The daily usage in hours.
     */
    public double getDailyUsageHours() {
        return dailyUsageHours;
    }

    // --- Setters (required for Firebase deserialization and potential updates) ---

    /**
     * Sets the unique ID of the appliance.
     * @param id The appliance ID.
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Sets the name of the appliance.
     * @param name The appliance name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the power rating of the appliance in Watts.
     * @param powerRatingWatts The power rating in Watts.
     */
    public void setPowerRatingWatts(double powerRatingWatts) {
        this.powerRatingWatts = powerRatingWatts;
    }

    /**
     * Sets the daily usage hours of the appliance.
     * @param dailyUsageHours The daily usage in hours.
     */
    public void setDailyUsageHours(double dailyUsageHours) {
        this.dailyUsageHours = dailyUsageHours;
    }
}
