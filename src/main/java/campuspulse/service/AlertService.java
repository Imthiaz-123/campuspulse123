package campuspulse.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import campuspulse.model.Alert;
import campuspulse.model.AlertStatus;
import campuspulse.model.AlertType;
import campuspulse.model.AnomalySeverity;
import campuspulse.model.UtilityReading;
import campuspulse.model.UtilityType;
import campuspulse.model.WaterAnomaly;

/**
 * Detects water anomalies and manages alerts.
 */
public class AlertService {

    private final DataService dataService;

    public AlertService(DataService dataService) {
        this.dataService = dataService;
    }

    public List<WaterAnomaly> getAllAnomalies() {
        return dataService.getAnomalies();
    }

    public List<Alert> getAllAlerts() {
        return dataService.getAlerts();
    }

    public void updateAlertStatus(int alertId, AlertStatus status) {
        dataService.getAlerts().stream()
                .filter(a -> a.getId() == alertId)
                .findFirst()
                .ifPresent(a -> a.setStatus(status));
    }

    public void deleteAlert(int alertId) {
        dataService.getAlerts().removeIf(a -> a.getId() == alertId);
    }

    /**
     * Runs rule-based anomaly detection over current water readings.
     * Returns the list of detected anomalies (also stored in the data service).
     */
    public List<WaterAnomaly> detectAnomalies() {
        List<WaterAnomaly> detected = new ArrayList<>();
        List<UtilityReading> waterReadings = dataService.getReadings().stream()
                .filter(r -> r.getType() == UtilityType.WATER)
                .collect(Collectors.toList());

        for (UtilityReading r : waterReadings) {
            double expected = 250;
            double diff = r.getConsumption() - expected;
            if (diff > 100) {
                AnomalySeverity severity = diff > 150 ? AnomalySeverity.CRITICAL
                        : diff > 120 ? AnomalySeverity.HIGH
                        : diff > 100 ? AnomalySeverity.MEDIUM : AnomalySeverity.LOW;
                WaterAnomaly anomaly = new WaterAnomaly(dataService.nextAnomalyId(),
                        r.getHostelId(), r.getHostelName(), r.getDate(),
                        r.getConsumption(), expected, severity, "Detected");
                dataService.getAnomalies().add(anomaly);
                detected.add(anomaly);

                if (severity == AnomalySeverity.CRITICAL || severity == AnomalySeverity.HIGH) {
                    Alert alert = new Alert(dataService.nextAlertId(), r.getHostelId(), r.getHostelName(),
                            AlertType.WATER_LEAK,
                            "Water usage " + (int) r.getConsumption() + "L exceeds expected "
                                    + (int) expected + "L — possible leak detected.",
                            severity, java.time.LocalDateTime.now(), AlertStatus.ACTIVE);
                    dataService.getAlerts().add(alert);
                }
            }
        }
        return detected;
    }

    public long getActiveAlertCount() {
        return dataService.getAlerts().stream()
                .filter(a -> a.getStatus() == AlertStatus.ACTIVE)
                .count();
    }
}
