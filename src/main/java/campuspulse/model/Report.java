package campuspulse.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Metadata and content for a generated report.
 */
public class Report {

    private final ReportType type;
    private final LocalDateTime generatedAt;
    private final String content;
    private final LocalDate fromDate;
    private final LocalDate toDate;
    private final String hostelFilter;

    public Report(ReportType type, LocalDateTime generatedAt, String content,
                  LocalDate fromDate, LocalDate toDate, String hostelFilter) {
        this.type = type;
        this.generatedAt = generatedAt;
        this.content = content;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.hostelFilter = hostelFilter;
    }

    public ReportType getType() {
        return type;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public String getContent() {
        return content;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public String getHostelFilter() {
        return hostelFilter;
    }
}
