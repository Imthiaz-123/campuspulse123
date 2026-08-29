package campuspulse.controller;

import java.util.List;
import campuspulse.model.RankingEntry;
import campuspulse.service.DataService;
import campuspulse.service.RankingService;

/**
 * Provides hostel ranking data to the ranking view.
 */
public class RankingController {

    private final RankingService rankingService;

    public RankingController(DataService dataService) {
        this.rankingService = new RankingService(dataService);
    }

    public List<RankingEntry> getRankings() {
        return rankingService.getRankings();
    }

    public double getAverageEfficiency() {
        return rankingService.getAverageEfficiency();
    }
}
