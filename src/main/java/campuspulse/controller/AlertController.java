package campuspulse.controller;

import java.util.List;
import campuspulse.model.Alert;
import campuspulse.model.AlertStatus;
import campuspulse.model.WaterAnomaly;
import campuspulse.service.AlertService;
import campuspulse.service.DataService;

/**
 * Coordinates anomaly detection and alert management.
 */
public class AlertController {

    private final AlertService alertService;

    public AlertController(DataService dataService) {
        this.alertService = new AlertService(dataService);
    }

    public List<WaterAnomaly> getAnomalies() {
        return alertService.getAllAnomalies();
    }

    public List<Alert> getAlerts() {
        return alertService.getAllAlerts();
    }

    public void updateAlertStatus(int alertId, AlertStatus status) {
        alertService.updateAlertStatus(alertId, status);
    }

    public void deleteAlert(int alertId) {
        alertService.deleteAlert(alertId);
    }

    public List<WaterAnomaly> runDetection() {
        return alertService.detectAnomalies();
    }
}
