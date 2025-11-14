package src;

public class Player {
    public String name;
    public String position;
    public int cost;
    public int positionRank;
    public int overallRank;

    public Player(String name, String position, int cost, int positionRank, int overallRank) {
        this.name = name;
        this.position = position;
        this.cost = cost;
        this.positionRank = positionRank;
        this.overallRank = overallRank;
    }

    @Override
    public String toString() {
        return name + " (" + position + ") - Cost: $" + cost + " - OverallRank: " + overallRank;
    }
}
