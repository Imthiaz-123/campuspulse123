package campuspulse.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import campuspulse.model.Hostel;
import campuspulse.model.ReadingStatus;
import campuspulse.model.UtilityReading;
import campuspulse.model.UtilityType;

/**
 * Handles utility reading CRUD operations and filtering.
 */
public class UtilityService {

    private final DataService dataService;

    public UtilityService(DataService dataService) {
        this.dataService = dataService;
    }

    public List<UtilityReading> getAllReadings() {
        return dataService.getReadings();
    }

    public List<UtilityReading> getReadingsByType(UtilityType type) {
        return dataService.getReadings().stream()
                .filter(r -> r.getType() == type)
                .collect(Collectors.toList());
    }

    /**
     * Adds a new utility reading after validating the values.
     * Returns null on success, or an error message.
     */
    public String addReading(int hostelId, UtilityType type, LocalDate date,
                             double previousReading, double currentReading) {
        Hostel hostel = dataService.findHostelById(hostelId);
        if (hostel == null) {
            return "Please select a hostel.";
        }
        if (date == null) {
            return "Date is required.";
        }
        if (currentReading < previousReading) {
            return "Current reading cannot be less than previous reading.";
        }
        if (currentReading < 0 || previousReading < 0) {
            return "Readings cannot be negative.";
        }
        double consumption = currentReading - previousReading;
        String unit = type == UtilityType.ELECTRICITY ? "kWh" : "L";
        double threshold = type == UtilityType.ELECTRICITY ? 130 : 320;
        double warn = type == UtilityType.ELECTRICITY ? 100 : 260;
        ReadingStatus status = consumption > threshold ? ReadingStatus.CRITICAL
                : consumption > warn ? ReadingStatus.WARNING : ReadingStatus.NORMAL;
        UtilityReading reading = new UtilityReading(dataService.nextReadingId(), hostelId, hostel.getName(),
                type, date, previousReading, currentReading, unit, status);
        dataService.getReadings().add(reading);
        return null;
    }

    /**
     * Updates an existing reading by id. Returns null on success.
     */
    public String updateReading(int readingId, int hostelId, LocalDate date,
                                double previousReading, double currentReading) {
        UtilityReading existing = dataService.getReadings().stream()
                .filter(r -> r.getId() == readingId).findFirst().orElse(null);
        if (existing == null) {
            return "Reading not found.";
        }
        Hostel hostel = dataService.findHostelById(hostelId);
        if (hostel == null) {
            return "Please select a hostel.";
        }
        if (currentReading < previousReading) {
            return "Current reading cannot be less than previous reading.";
        }
        double consumption = currentReading - previousReading;
        double threshold = existing.getType() == UtilityType.ELECTRICITY ? 130 : 320;
        double warn = existing.getType() == UtilityType.ELECTRICITY ? 100 : 260;
        ReadingStatus status = consumption > threshold ? ReadingStatus.CRITICAL
                : consumption > warn ? ReadingStatus.WARNING : ReadingStatus.NORMAL;
        UtilityReading updated = new UtilityReading(readingId, hostelId, hostel.getName(),
                existing.getType(), date, previousReading, currentReading, existing.getUnit(), status);
        dataService.getReadings().remove(existing);
        dataService.getReadings().add(updated);
        return null;
    }

    public void deleteReading(int readingId) {
        dataService.getReadings().removeIf(r -> r.getId() == readingId);
    }

    /**
     * Filters readings by hostel, date range, utility type and status.
     */
    public List<UtilityReading> filterReadings(Integer hostelId, LocalDate fromDate, LocalDate toDate,
                                               UtilityType type, ReadingStatus status) {
        return dataService.getReadings().stream()
                .filter(r -> hostelId == null || r.getHostelId() == hostelId)
                .filter(r -> fromDate == null || !r.getDate().isBefore(fromDate))
                .filter(r -> toDate == null || !r.getDate().isAfter(toDate))
                .filter(r -> type == null || r.getType() == type)
                .filter(r -> status == null || r.getStatus() == status)
                .collect(Collectors.toList());
    }

    public double getTotalConsumption(UtilityType type) {
        return dataService.getReadings().stream()
                .filter(r -> r.getType() == type)
                .mapToDouble(UtilityReading::getConsumption)
                .sum();
    }
}
