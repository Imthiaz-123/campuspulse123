package campuspulse.web;

import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;
import campuspulse.model.*;
import campuspulse.service.*;

@RestController
@RequestMapping("/api")
public class CampusPulseApi {
    private final DataService data;
    private final AuthenticationService auth;
    private final RankingService ranking;
    private final ReportService reports;
    private final UtilityService utility;
    private final AlertService alerts;
    private final WebUserStore users = new WebUserStore();

    public CampusPulseApi(DataService data, AuthenticationService auth,
                          RankingService ranking, ReportService reports) {
        this.data = data;
        this.auth = auth;
        this.ranking = ranking;
        this.reports = reports;
        this.utility = new UtilityService(data);
        this.alerts = new AlertService(data);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody WebModels.LoginRequest req, HttpSession session) {
        if (req == null || req.username() == null || req.username().isBlank()
                || req.password() == null || req.password().isBlank() || req.role() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username, password and role are required."));
        }
        User user = auth.login(req.username(), req.password());
        if (user == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid username or password."));
        if (user.getRole() != req.role()) return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Selected role does not match this account."));
        session.setAttribute("user", user);
        return ResponseEntity.ok(Map.of("username", user.getUsername(), "role", user.getRole().name()));
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        return Map.of("ok", true);
    }

    @GetMapping("/session")
    public ResponseEntity<?> session(HttpSession session) {
        User u = current(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("authenticated", false));
        return ResponseEntity.ok(Map.of("authenticated", true, "username", u.getUsername(), "role", u.getRole().name()));
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(HttpSession s) {
        requireLogin(s);
        Map<String, String> stats = new LinkedHashMap<>();
        stats.put("electricity", String.format("%.1f kWh", utility.getTotalConsumption(UtilityType.ELECTRICITY)));
        stats.put("water", String.format("%.1f L", utility.getTotalConsumption(UtilityType.WATER)));
        stats.put("alerts", String.valueOf(alerts.getActiveAlertCount()));
        stats.put("anomalies", String.valueOf(alerts.getAllAnomalies().size()));
        stats.put("efficiency", String.format("%.1f%%", ranking.getAverageEfficiency()));
        stats.put("hostels", String.valueOf(ranking.getRankings().size()));
        stats.put("bestHostel", ranking.getBestHostelName());
        return Map.of("stats", stats, "rankings", ranking.getRankings(), "alerts", alerts.getAllAlerts());
    }

    @GetMapping("/hostels")
    public List<Hostel> hostels(HttpSession s) { requireLogin(s); return data.getHostels(); }

    @PutMapping("/hostels/{id}")
    public ResponseEntity<?> updateHostel(@PathVariable int id, @RequestBody WebModels.HostelUpdateRequest r, HttpSession s) {
        requireRole(s, UserRole.ADMIN);
        String err = data.updateHostel(id, r.name(), r.capacity(), r.currentStudents(), r.vacatedStudents());
        return err == null ? ResponseEntity.ok(Map.of("ok", true)) : ResponseEntity.badRequest().body(Map.of("error", err));
    }

    @GetMapping("/readings")
    public List<UtilityReading> readings(@RequestParam(required=false) Integer hostelId,
                                         @RequestParam(required=false) String from,
                                         @RequestParam(required=false) String to,
                                         @RequestParam(required=false) UtilityType type,
                                         @RequestParam(required=false) ReadingStatus status,
                                         HttpSession s) {
        requireLogin(s);
        return utility.filterReadings(hostelId, parseDate(from), parseDate(to), type, status);
    }

    @PostMapping("/readings")
    public ResponseEntity<?> addReading(@RequestBody WebModels.ReadingRequest r, HttpSession s) {
        requireStaff(s);
        try {
            String err = utility.addReading(r.hostelId(), UtilityType.valueOf(r.type()), LocalDate.parse(r.date()), r.previousReading(), r.currentReading());
            return err == null ? ResponseEntity.ok(Map.of("ok", true)) : ResponseEntity.badRequest().body(Map.of("error", err));
        } catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", "Invalid reading data.")); }
    }

    @PutMapping("/readings/{id}")
    public ResponseEntity<?> updateReading(@PathVariable int id, @RequestBody WebModels.ReadingUpdateRequest r, HttpSession s) {
        requireStaff(s);
        try {
            String err = utility.updateReading(id, r.hostelId(), LocalDate.parse(r.date()), r.previousReading(), r.currentReading());
            return err == null ? ResponseEntity.ok(Map.of("ok", true)) : ResponseEntity.badRequest().body(Map.of("error", err));
        } catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", "Invalid reading data.")); }
    }

    @DeleteMapping("/readings/{id}")
    public Map<String, Object> deleteReading(@PathVariable int id, HttpSession s) {
        requireStaff(s); utility.deleteReading(id); return Map.of("ok", true);
    }

    @GetMapping("/anomalies")
    public List<WaterAnomaly> anomalies(HttpSession s) { requireLogin(s); return alerts.getAllAnomalies(); }

    @PostMapping("/anomalies/detect")
    public Map<String, Object> detect(HttpSession s) {
        requireStaff(s); List<WaterAnomaly> found = alerts.detectAnomalies(); return Map.of("count", found.size(), "anomalies", found);
    }

    @GetMapping("/alerts")
    public List<Alert> getAlerts(HttpSession s) { requireLogin(s); return alerts.getAllAlerts(); }

    @PutMapping("/alerts/{id}/status")
    public ResponseEntity<?> alertStatus(@PathVariable int id, @RequestBody WebModels.AlertStatusRequest r, HttpSession s) {
        requireStaff(s);
        try { alerts.updateAlertStatus(id, AlertStatus.valueOf(r.status())); return ResponseEntity.ok(Map.of("ok", true)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", "Invalid alert status.")); }
    }

    @DeleteMapping("/alerts/{id}")
    public Map<String, Object> deleteAlert(@PathVariable int id, HttpSession s) {
        requireStaff(s); alerts.deleteAlert(id); return Map.of("ok", true);
    }

    @GetMapping("/rankings")
    public Map<String, Object> rankings(HttpSession s) { requireLogin(s); return Map.of("rankings", ranking.getRankings(), "averageEfficiency", ranking.getAverageEfficiency()); }

    @GetMapping("/reports")
    public Map<String, Object> reportMeta(HttpSession s) { requireLogin(s); return Map.of("types", ReportType.values(), "hostels", data.getHostels()); }

    @PostMapping("/reports/generate")
    public ResponseEntity<?> generateReport(@RequestBody WebModels.ReportRequest r, HttpSession s) {
        requireStaff(s);
        try {
            Report report = reports.generateReport(r.type(), parseDate(r.from()), parseDate(r.to()), r.hostelFilter());
            return ResponseEntity.ok(report);
        } catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", "Could not generate report.")); }
    }

    @PostMapping("/reports/save")
    public ResponseEntity<?> saveReport(@RequestBody WebModels.ReportRequest r, HttpSession s) {
        requireStaff(s);
        try {
            Report report = reports.generateReport(r.type(), parseDate(r.from()), parseDate(r.to()), r.hostelFilter());
            String path = reports.saveReport(report);
            return ResponseEntity.ok(Map.of("ok", true, "path", path, "report", report));
        } catch (IOException e) { return ResponseEntity.internalServerError().body(Map.of("error", "Could not save report.")); }
    }

    @GetMapping("/accounts")
    public List<UserAccount> accounts(HttpSession s) { requireRole(s, UserRole.ADMIN); return users.getAccounts(); }

    @PostMapping("/accounts")
    public ResponseEntity<?> addAccount(@RequestBody WebModels.AccountRequest r, HttpSession s) {
        requireRole(s, UserRole.ADMIN); String err = users.addAccount(r.username(), r.role());
        return err == null ? ResponseEntity.ok(Map.of("ok", true)) : ResponseEntity.badRequest().body(Map.of("error", err));
    }

    @PutMapping("/accounts/{username}")
    public ResponseEntity<?> updateAccount(@PathVariable String username, @RequestBody WebModels.AccountRequest r, HttpSession s) {
        requireRole(s, UserRole.ADMIN); String err = users.updateAccount(username, r.role(), Boolean.TRUE.equals(r.enabled()));
        return err == null ? ResponseEntity.ok(Map.of("ok", true)) : ResponseEntity.badRequest().body(Map.of("error", err));
    }

    @DeleteMapping("/accounts/{username}")
    public Map<String, Object> deleteAccount(@PathVariable String username, HttpSession s) {
        requireRole(s, UserRole.ADMIN); users.deleteAccount(username); return Map.of("ok", true);
    }

    private User current(HttpSession s) { return (User) s.getAttribute("user"); }
    private void requireLogin(HttpSession s) { if (current(s) == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login required"); }
    private void requireStaff(HttpSession s) { User u = current(s); if (u == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login required"); if (u.getRole() == UserRole.STUDENT) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Students have read-only access"); }
    private void requireRole(HttpSession s, UserRole role) { User u = current(s); if (u == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login required"); if (u.getRole() != role) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required"); }
    private LocalDate parseDate(String value) { return value == null || value.isBlank() ? null : LocalDate.parse(value); }
}
