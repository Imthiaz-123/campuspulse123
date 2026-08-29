package campuspulse.model;

/**
 * A single hostel's efficiency ranking entry.
 */
public class RankingEntry {

    private final int hostelId;
    private final String hostelName;
    private final double electricityUsage;
    private final double waterUsage;
    private final double efficiencyScore;
    private final double efficiencyPercent;
    private int rank;

    public RankingEntry(int hostelId, String hostelName, double electricityUsage,
                        double waterUsage, double efficiencyScore, double efficiencyPercent) {
        this.hostelId = hostelId;
        this.hostelName = hostelName;
        this.electricityUsage = electricityUsage;
        this.waterUsage = waterUsage;
        this.efficiencyScore = efficiencyScore;
        this.efficiencyPercent = efficiencyPercent;
    }

    public int getHostelId() {
        return hostelId;
    }

    public String getHostelName() {
        return hostelName;
    }

    public double getElectricityUsage() {
        return electricityUsage;
    }

    public double getWaterUsage() {
        return waterUsage;
    }

    public double getEfficiencyScore() {
        return efficiencyScore;
    }

    public double getEfficiencyPercent() {
        return efficiencyPercent;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }
}
