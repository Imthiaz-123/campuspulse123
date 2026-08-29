package campuspulse.web;

import campuspulse.model.ReportType;
import campuspulse.model.UserRole;

public final class WebModels {
    private WebModels() {}

    public record LoginRequest(String username, String password, UserRole role) {}
    public record ReadingRequest(int hostelId, String type, String date, double previousReading, double currentReading) {}
    public record ReadingUpdateRequest(int hostelId, String date, double previousReading, double currentReading) {}
    public record AlertStatusRequest(String status) {}
    public record ReportRequest(ReportType type, String from, String to, String hostelFilter) {}
    public record HostelUpdateRequest(String name, int capacity, int currentStudents, int vacatedStudents) {}
    public record AccountRequest(String username, UserRole role, Boolean enabled) {}
}
