package campuspulse.model;

/**
 * A water anomaly detected by the anomaly-detection rules.
 */
public class WaterAnomaly {

    private final int id;
    private final int hostelId;
    private final String hostelName;
    private final java.time.LocalDate date;
    private final double actualUsage;
    private final double expectedUsage;
    private final double difference;
    private final AnomalySeverity severity;
    private final String status;

    public WaterAnomaly(int id, int hostelId, String hostelName, java.time.LocalDate date,
                        double actualUsage, double expectedUsage, AnomalySeverity severity, String status) {
        this.id = id;
        this.hostelId = hostelId;
        this.hostelName = hostelName;
        this.date = date;
        this.actualUsage = actualUsage;
        this.expectedUsage = expectedUsage;
        this.difference = actualUsage - expectedUsage;
        this.severity = severity;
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

    public java.time.LocalDate getDate() {
        return date;
    }

    public double getActualUsage() {
        return actualUsage;
    }

    public double getExpectedUsage() {
        return expectedUsage;
    }

    public double getDifference() {
        return difference;
    }

    public AnomalySeverity getSeverity() {
        return severity;
    }

    public String getStatus() {
        return status;
    }
}
