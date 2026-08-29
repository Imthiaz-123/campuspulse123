package campuspulse.controller;

import java.io.IOException;
import java.time.LocalDate;
import campuspulse.model.Report;
import campuspulse.model.ReportType;
import campuspulse.service.DataService;
import campuspulse.service.RankingService;
import campuspulse.service.ReportService;

/**
 * Coordinates report generation and file export.
 */
public class ReportController {

    private final ReportService reportService;

    public ReportController(DataService dataService, RankingService rankingService) {
        this.reportService = new ReportService(dataService, rankingService);
    }

    public Report generateReport(ReportType type, LocalDate from, LocalDate to, String hostelFilter) {
        return reportService.generateReport(type, from, to, hostelFilter);
    }

    public String saveReport(Report report) throws IOException {
        return reportService.saveReport(report);
    }
}
