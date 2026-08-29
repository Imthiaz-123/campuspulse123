package campuspulse.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import campuspulse.model.User;
import campuspulse.model.UserRole;
import campuspulse.service.AlertService;
import campuspulse.service.DataService;
import campuspulse.service.RankingService;
import campuspulse.service.UtilityService;

/**
 * Provides aggregated dashboard statistics to the dashboard view.
 */
public class DashboardController {

    private final UtilityService utilityService;
    private final AlertService alertService;
    private final RankingService rankingService;

    public DashboardController(DataService dataService) {
        this.utilityService = new UtilityService(dataService);
        this.alertService = new AlertService(dataService);
        this.rankingService = new RankingService(dataService);
    }

    public Map<String, String> getStats() {
        Map<String, String> stats = new HashMap<>();
        stats.put("electricity", String.format("%.1f kWh", utilityService.getTotalConsumption(
                campuspulse.model.UtilityType.ELECTRICITY)));
        stats.put("water", String.format("%.1f L", utilityService.getTotalConsumption(
                campuspulse.model.UtilityType.WATER)));
        stats.put("alerts", String.valueOf(alertService.getActiveAlertCount()));
        stats.put("anomalies", String.valueOf(alertService.getAllAnomalies().size()));
        stats.put("efficiency", String.format("%.1f%%", rankingService.getAverageEfficiency()));
        stats.put("hostels", String.valueOf(rankingService.getRankings().size()));
        stats.put("bestHostel", rankingService.getBestHostelName());
        return stats;
    }

    /**
     * Returns estimated utility costs for the admin-only cost overview.
     * Electricity: ₹8 per kWh. Water: ₹0.05 per litre.
     */
    public Map<String, String> getCostStats() {
        double elecConsumption = utilityService.getTotalConsumption(
                campuspulse.model.UtilityType.ELECTRICITY);
        double waterConsumption = utilityService.getTotalConsumption(
                campuspulse.model.UtilityType.WATER);
        double elecCost = elecConsumption * 8.0;
        double waterCost = waterConsumption * 0.05;
        double total = elecCost + waterCost;
        Map<String, String> costs = new HashMap<>();
        costs.put("elecCost", String.format("\u20b9%.2f", elecCost));
        costs.put("waterCost", String.format("\u20b9%.2f", waterCost));
        costs.put("totalCost", String.format("\u20b9%.2f", total));
        return costs;
    }
}
