package campuspulse.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import campuspulse.model.Alert;
import campuspulse.model.RankingEntry;
import campuspulse.model.Report;
import campuspulse.model.ReportType;
import campuspulse.model.UtilityReading;
import campuspulse.model.UtilityType;
import campuspulse.model.WaterAnomaly;

/**
 * Generates CSV/text reports from current application data and saves them to a
 * reports directory under the project root.
 */
public class ReportService {

    private final DataService dataService;
    private final RankingService rankingService;
    private static final Path REPORT_DIR = Paths.get("reports");

    public ReportService(DataService dataService, RankingService rankingService) {
        this.dataService = dataService;
        this.rankingService = rankingService;
    }

    public Report generateReport(ReportType type, LocalDate from, LocalDate to, String hostelFilter) {
        String content = switch (type) {
            case UTILITY_USAGE -> buildUtilityUsageReport(from, to, hostelFilter);
            case WATER_ANOMALY -> buildWaterAnomalyReport(from, to, hostelFilter);
            case ALERT_HISTORY -> buildAlertHistoryReport(from, to, hostelFilter);
            case ENERGY_EFFICIENCY_RANKING -> buildEfficiencyReport();
        };
        return new Report(type, LocalDateTime.now(), content, from, to, hostelFilter);
    }

    private String buildUtilityUsageReport(LocalDate from, LocalDate to, String hostelFilter) {
        StringBuilder sb = new StringBuilder();
        sb.append("CAMPUSPULSE — UTILITY USAGE REPORT\n");
        sb.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");
        sb.append("Period: ").append(from != null ? from : "all").append(" to ").append(to != null ? to : "all").append("\n");
        sb.append("Hostel: ").append(hostelFilter != null ? hostelFilter : "All").append("\n\n");
        sb.append("Hostel,Type,Date,Previous,Current,Consumption,Unit,Status\n");
        for (UtilityReading r : dataService.getReadings()) {
            if (hostelFilter != null && !hostelFilter.equals("All") && !hostelFilter.equals(r.getHostelName())) {
                continue;
            }
            if (from != null && r.getDate().isBefore(from)) continue;
            if (to != null && r.getDate().isAfter(to)) continue;
            sb.append(String.format("%s,%s,%s,%.2f,%.2f,%.2f,%s,%s%n",
                    r.getHostelName(), r.getType(), r.getDate(),
                    r.getPreviousReading(), r.getCurrentReading(), r.getConsumption(),
                    r.getUnit(), r.getStatus()));
        }
        return sb.toString();
    }

    private String buildWaterAnomalyReport(LocalDate from, LocalDate to, String hostelFilter) {
        StringBuilder sb = new StringBuilder();
        sb.append("CAMPUSPULSE — WATER ANOMALY REPORT\n");
        sb.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n\n");
        sb.append("Hostel,Date,Actual Usage,Expected Usage,Difference,Severity,Status\n");
        for (WaterAnomaly a : dataService.getAnomalies()) {
            if (hostelFilter != null && !hostelFilter.equals("All") && !hostelFilter.equals(a.getHostelName())) {
                continue;
            }
            if (from != null && a.getDate().isBefore(from)) continue;
            if (to != null && a.getDate().isAfter(to)) continue;
            sb.append(String.format("%s,%s,%.2f,%.2f,%.2f,%s,%s%n",
                    a.getHostelName(), a.getDate(), a.getActualUsage(),
                    a.getExpectedUsage(), a.getDifference(), a.getSeverity(), a.getStatus()));
        }
        return sb.toString();
    }

    private String buildAlertHistoryReport(LocalDate from, LocalDate to, String hostelFilter) {
        StringBuilder sb = new StringBuilder();
        sb.append("CAMPUSPULSE — ALERT HISTORY REPORT\n");
        sb.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n\n");
        sb.append("ID,Hostel,Type,Description,Severity,Date/Time,Status\n");
        for (Alert a : dataService.getAlerts()) {
            if (hostelFilter != null && !hostelFilter.equals("All") && !hostelFilter.equals(a.getHostelName())) {
                continue;
            }
            sb.append(String.format("%d,%s,%s,\"%s\",%s,%s,%s%n",
                    a.getId(), a.getHostelName(), a.getType(), a.getDescription(),
                    a.getSeverity(), a.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    a.getStatus()));
        }
        return sb.toString();
    }

    private String buildEfficiencyReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("CAMPUSPULSE — ENERGY EFFICIENCY RANKING REPORT\n");
        sb.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n\n");
        sb.append("Rank,Hostel,Electricity Usage,Water Usage,Efficiency Score,Efficiency %\n");
        for (RankingEntry e : rankingService.getRankings()) {
            sb.append(String.format("%d,%s,%.2f,%.2f,%.2f,%.1f%%%n",
                    e.getRank(), e.getHostelName(), e.getElectricityUsage(),
                    e.getWaterUsage(), e.getEfficiencyScore(), e.getEfficiencyPercent()));
        }
        return sb.toString();
    }

    /**
     * Saves the report to the reports directory. Returns the file path.
     */
    public String saveReport(Report report) throws IOException {
        Files.createDirectories(REPORT_DIR);
        String timestamp = report.getGeneratedAt().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = report.getType().name().toLowerCase() + "_" + timestamp + ".csv";
        Path file = REPORT_DIR.resolve(filename);
        Files.writeString(file, report.getContent());
        return file.toAbsolutePath().toString();
    }
}
