package campuspulse.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import campuspulse.model.Hostel;
import campuspulse.model.RankingEntry;
import campuspulse.model.UtilityReading;
import campuspulse.model.UtilityType;

/**
 * Calculates energy efficiency scores and hostel rankings.
 */
public class RankingService {

    private final DataService dataService;

    public RankingService(DataService dataService) {
        this.dataService = dataService;
    }

    /**
     * Computes efficiency for each hostel and returns a ranked list.
     * Lower consumption = higher efficiency = better rank.
     */
    public List<RankingEntry> getRankings() {
        List<RankingEntry> entries = new ArrayList<>();
        for (Hostel h : dataService.getHostels()) {
            double electricity = dataService.getReadings().stream()
                    .filter(r -> r.getHostelId() == h.getId() && r.getType() == UtilityType.ELECTRICITY)
                    .mapToDouble(UtilityReading::getConsumption)
                    .sum();
            double water = dataService.getReadings().stream()
                    .filter(r -> r.getHostelId() == h.getId() && r.getType() == UtilityType.WATER)
                    .mapToDouble(UtilityReading::getConsumption)
                    .sum();
            double score = calculateScore(electricity, water, h.getCapacity());
            double percent = Math.max(0, Math.min(100, (score / 1000) * 100));
            entries.add(new RankingEntry(h.getId(), h.getName(), electricity, water, score, percent));
        }
        entries.sort(Comparator.comparingDouble(RankingEntry::getEfficiencyScore).reversed());
        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setRank(i + 1);
        }
        return entries;
    }

    /**
     * Score formula: higher capacity and lower consumption = higher score.
     * Score = capacity * 100 - (electricity * 0.5 + water * 0.1)
     */
    private double calculateScore(double electricity, double water, int capacity) {
        return Math.max(0, capacity * 10 - (electricity * 0.5 + water * 0.1));
    }

    public double getAverageEfficiency() {
        List<RankingEntry> rankings = getRankings();
        return rankings.stream()
                .mapToDouble(RankingEntry::getEfficiencyPercent)
                .average()
                .orElse(0);
    }

    public String getBestHostelName() {
        return getRankings().stream().findFirst()
                .map(RankingEntry::getHostelName)
                .orElse("N/A");
    }
}
