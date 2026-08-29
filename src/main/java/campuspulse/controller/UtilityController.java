package campuspulse.controller;

import java.time.LocalDate;
import java.util.List;
import campuspulse.model.Hostel;
import campuspulse.model.ReadingStatus;
import campuspulse.model.UtilityReading;
import campuspulse.model.UtilityType;
import campuspulse.service.DataService;
import campuspulse.service.UtilityService;

/**
 * Coordinates utility reading CRUD and filtering between views and services.
 */
public class UtilityController {

    private final UtilityService utilityService;
    private final DataService dataService;

    public UtilityController(DataService dataService) {
        this.dataService = dataService;
        this.utilityService = new UtilityService(dataService);
    }

    public List<Hostel> getHostels() {
        return dataService.getHostels();
    }

    public List<UtilityReading> getAllReadings() {
        return utilityService.getAllReadings();
    }

    public List<UtilityReading> getReadingsByType(UtilityType type) {
        return utilityService.getReadingsByType(type);
    }

    public String addReading(int hostelId, UtilityType type, LocalDate date,
                             double previousReading, double currentReading) {
        return utilityService.addReading(hostelId, type, date, previousReading, currentReading);
    }

    public String updateReading(int readingId, int hostelId, LocalDate date,
                                double previousReading, double currentReading) {
        return utilityService.updateReading(readingId, hostelId, date, previousReading, currentReading);
    }

    public void deleteReading(int readingId) {
        utilityService.deleteReading(readingId);
    }

    public List<UtilityReading> filterReadings(Integer hostelId, LocalDate from, LocalDate to,
                                               UtilityType type, ReadingStatus status) {
        return utilityService.filterReadings(hostelId, from, to, type, status);
    }
}
