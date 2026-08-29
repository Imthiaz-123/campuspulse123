package campuspulse.model;

import java.time.LocalDateTime;

/**
 * An alert raised when anomalous utility consumption is detected.
 */
public class Alert {

    private final int id;
    private final int hostelId;
    private final String hostelName;
    private final AlertType type;
    private final String description;
    private final AnomalySeverity severity;
    private final LocalDateTime dateTime;
    private AlertStatus status;

    public Alert(int id, int hostelId, String hostelName, AlertType type, String description,
                 AnomalySeverity severity, LocalDateTime dateTime, AlertStatus status) {
        this.id = id;
        this.hostelId = hostelId;
        this.hostelName = hostelName;
        this.type = type;
        this.description = description;
        this.severity = severity;
        this.dateTime = dateTime;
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

    public AlertType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public AnomalySeverity getSeverity() {
        return severity;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }
}
