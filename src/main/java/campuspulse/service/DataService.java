package campuspulse.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import campuspulse.model.Alert;
import campuspulse.model.AlertStatus;
import campuspulse.model.AlertType;
import campuspulse.model.AnomalySeverity;
import campuspulse.model.Hostel;
import campuspulse.model.ReadingStatus;
import campuspulse.model.UtilityReading;
import campuspulse.model.UtilityType;
import campuspulse.model.WaterAnomaly;

/**
 * Central in-memory data store for CampusPulse.
 *
 * Seeds realistic demo data on construction so the application works without an
 * external database. Other services read from and mutate the lists held here.
 */
public class DataService {

    private final List<Hostel> hostels = new ArrayList<>();
    private final List<UtilityReading> readings = new ArrayList<>();
    private final List<WaterAnomaly> anomalies = new ArrayList<>();
    private final List<Alert> alerts = new ArrayList<>();

    private int nextReadingId = 1;
    private int nextAnomalyId = 1;
    private int nextAlertId = 1;

    public DataService() {
        seedHostels();
        seedReadings();
        seedAnomalies();
        seedAlerts();
    }

    private void seedHostels() {
        hostels.add(new Hostel(1, "Aryabhatta Hostel", 120, 4, 110, 8));
        hostels.add(new Hostel(2, "Bhaskara Hostel", 100, 3, 92, 5));
        hostels.add(new Hostel(3, "Chanakya Hostel", 140, 5, 128, 12));
        hostels.add(new Hostel(4, "Gandhi Hostel", 90, 3, 78, 6));
        hostels.add(new Hostel(5, "Tagore Hostel", 110, 4, 95, 10));
    }

    private void seedReadings() {
        LocalDate today = LocalDate.now();
        // Electricity readings for the last 6 days for each hostel
        for (Hostel h : hostels) {
            double prev = 1000 + h.getId() * 100;
            for (int i = 5; i >= 0; i--) {
                LocalDate date = today.minusDays(i);
                double usage = 80 + h.getId() * 10 + (i % 2 == 0 ? 15 : 0);
                double curr = prev + usage;
                ReadingStatus status = usage > 130 ? ReadingStatus.CRITICAL
                        : usage > 100 ? ReadingStatus.WARNING : ReadingStatus.NORMAL;
                readings.add(new UtilityReading(nextReadingId++, h.getId(), h.getName(),
                        UtilityType.ELECTRICITY, date, prev, curr, "kWh", status));
                prev = curr;
            }
        }
        // Water readings for the last 6 days for each hostel
        for (Hostel h : hostels) {
            double prev = 5000 + h.getId() * 200;
            for (int i = 5; i >= 0; i--) {
                LocalDate date = today.minusDays(i);
                double usage = 200 + h.getId() * 20 + (i % 2 == 0 ? 30 : 0);
                double curr = prev + usage;
                ReadingStatus status = usage > 320 ? ReadingStatus.CRITICAL
                        : usage > 260 ? ReadingStatus.WARNING : ReadingStatus.NORMAL;
                readings.add(new UtilityReading(nextReadingId++, h.getId(), h.getName(),
                        UtilityType.WATER, date, prev, curr, "L", status));
                prev = curr;
            }
        }
    }

    private void seedAnomalies() {
        LocalDate today = LocalDate.now();
        anomalies.add(new WaterAnomaly(nextAnomalyId++, 1, "Aryabhatta Hostel", today.minusDays(1),
                380, 250, AnomalySeverity.CRITICAL, "Open"));
        anomalies.add(new WaterAnomaly(nextAnomalyId++, 3, "Chanakya Hostel", today.minusDays(2),
                340, 260, AnomalySeverity.HIGH, "Open"));
        anomalies.add(new WaterAnomaly(nextAnomalyId++, 5, "Tagore Hostel", today.minusDays(3),
                310, 250, AnomalySeverity.MEDIUM, "Under Review"));
        anomalies.add(new WaterAnomaly(nextAnomalyId++, 2, "Bhaskara Hostel", today.minusDays(1),
                290, 240, AnomalySeverity.LOW, "Open"));
        anomalies.add(new WaterAnomaly(nextAnomalyId++, 4, "Gandhi Hostel", today.minusDays(2),
                350, 230, AnomalySeverity.HIGH, "Under Review"));
    }

    private void seedAlerts() {
        alerts.add(new Alert(nextAlertId++, 1, "Aryabhatta Hostel", AlertType.WATER_LEAK,
                "Water usage 380L exceeds expected 250L — possible leak detected.",
                AnomalySeverity.CRITICAL, java.time.LocalDateTime.now().minusDays(1), AlertStatus.ACTIVE));
        alerts.add(new Alert(nextAlertId++, 3, "Chanakya Hostel", AlertType.HIGH_WATER_USAGE,
                "Water consumption 340L above normal threshold.",
                AnomalySeverity.HIGH, java.time.LocalDateTime.now().minusDays(2), AlertStatus.ACTIVE));
        alerts.add(new Alert(nextAlertId++, 1, "Aryabhatta Hostel", AlertType.HIGH_ELECTRICITY_USAGE,
                "Electricity consumption 155kWh above normal range.",
                AnomalySeverity.MEDIUM, java.time.LocalDateTime.now().minusDays(1), AlertStatus.ACKNOWLEDGED));
        alerts.add(new Alert(nextAlertId++, 4, "Gandhi Hostel", AlertType.ABNORMAL_CONSUMPTION,
                "Abnormal consumption pattern detected over 24h window.",
                AnomalySeverity.HIGH, java.time.LocalDateTime.now().minusDays(2), AlertStatus.RESOLVED));
        alerts.add(new Alert(nextAlertId++, 5, "Tagore Hostel", AlertType.HIGH_WATER_USAGE,
                "Water usage 310L exceeds expected 250L.",
                AnomalySeverity.MEDIUM, java.time.LocalDateTime.now().minusDays(3), AlertStatus.ACTIVE));
    }

    public List<Hostel> getHostels() {
        return hostels;
    }

    public List<UtilityReading> getReadings() {
        return readings;
    }

    public List<WaterAnomaly> getAnomalies() {
        return anomalies;
    }

    public List<Alert> getAlerts() {
        return alerts;
    }

    public Hostel findHostelById(int id) {
        return hostels.stream().filter(h -> h.getId() == id).findFirst().orElse(null);
    }

    public int nextReadingId() {
        return nextReadingId++;
    }

    public int nextAnomalyId() {
        return nextAnomalyId++;
    }

    public int nextAlertId() {
        return nextAlertId++;
    }

    /**
     * Updates an existing hostel's editable fields. Returns null on success,
     * or a validation error message.
     */
    public String updateHostel(int id, String name, int capacity,
                                int currentStudents, int vacatedStudents) {
        Hostel hostel = findHostelById(id);
        if (hostel == null) {
            return "Hostel not found.";
        }
        if (name == null || name.isBlank()) {
            return "Hostel name is required.";
        }
        if (capacity < 0) {
            return "Capacity cannot be negative.";
        }
        if (currentStudents < 0) {
            return "Current student count cannot be negative.";
        }
        if (vacatedStudents < 0) {
            return "Vacated student count cannot be negative.";
        }
        if (currentStudents > capacity) {
            return "Current student count cannot exceed total capacity.";
        }
        hostel.setName(name.trim());
        hostel.setCapacity(capacity);
        hostel.setCurrentStudents(currentStudents);
        hostel.setVacatedStudents(vacatedStudents);
        return null;
    }
}
