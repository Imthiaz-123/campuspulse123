package campuspulse.model;

import java.time.LocalDate;

/**
 * A single meter reading for a hostel and utility type.
 * Consumption is calculated as currentReading - previousReading.
 */
public class UtilityReading {

    private final int id;
    private final int hostelId;
    private final String hostelName;
    private final UtilityType type;
    private final LocalDate date;
    private final double previousReading;
    private final double currentReading;
    private final double consumption;
    private final String unit;
    private final ReadingStatus status;

    public UtilityReading(int id, int hostelId, String hostelName, UtilityType type,
                          LocalDate date, double previousReading, double currentReading,
                          String unit, ReadingStatus status) {
        this.id = id;
        this.hostelId = hostelId;
        this.hostelName = hostelName;
        this.type = type;
        this.date = date;
        this.previousReading = previousReading;
        this.currentReading = currentReading;
        this.consumption = currentReading - previousReading;
        this.unit = unit;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getHostelId() {
        return hostelId;
    }

    public String getHostelName() {
        return hostelName;
    }

    public UtilityType getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getPreviousReading() {
        return previousReading;
    }

    public double getCurrentReading() {
        return currentReading;
    }

    public double getConsumption() {
        return consumption;
    }

    public String getUnit() {
        return unit;
    }

    public ReadingStatus getStatus() {
        return status;
    }
}
