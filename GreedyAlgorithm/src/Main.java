package src;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class Main {
    public static void main(String[] args) {
        HashMap<String, Integer> positionRanks = readPositions();
        HashMap<String, Player> players = readPlayers();

        selectGreedyTeam(players, positionRanks, 180, 8);
    }

    // Read GreedyPositions.csv into a HashMap
    static HashMap<String, Integer> readPositions() {
        HashMap<String, Integer> positionRanks = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("src/GreedyPositions.csv"))) {
            reader.readLine(); // Skip header

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                String position = parts[0].trim();
                int rank = Integer.parseInt(parts[1].trim());
                positionRanks.put(position, rank);
            }
            System.out.println("✓ Successfully read positions!");

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading positions: " + e.getMessage());
        }

        return positionRanks;
    }

    // Read GreedyPlayers.csv into a HashMap
    static HashMap<String, Player> readPlayers() {
        HashMap<String, Player> players = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("src/GreedyPlayers.csv"))) {
            reader.readLine(); // Skip header

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                String name = parts[0].trim();
                String position = parts[1].trim();
                int cost = Integer.parseInt(parts[2].trim());
                int positionRank = Integer.parseInt(parts[3].trim());
                int overallRank = Integer.parseInt(parts[4].trim());

                Player player = new Player(name, position, cost, positionRank, overallRank);
                players.put(name, player);
            }
            System.out.println("✓ Successfully read " + players.size() + " players!");

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading players: " + e.getMessage());
        }

        return players;
    }

    // Main greedy algorithm
    static void selectGreedyTeam(HashMap<String, Player> players, HashMap<String, Integer> positionRanks, int budget, int teamSize) {

        int budgetPerPlayer = budget / teamSize;
        System.out.println("Budget: $" + budget);
        System.out.println("Team Size: " + teamSize + " players");
        System.out.println("Budget per player: $" + budgetPerPlayer + "\n");

        ArrayList<String> sortedPositions = functions.sortPositionsByRank(positionRanks);
        HashMap<String, ArrayList<Player>> playersByPosition = functions.groupPlayersByPosition(players);
        functions.sortPlayersInEachPosition(playersByPosition);

        ArrayList<Player> selectedPlayers = new ArrayList<>();
        int totalCost = 0;

        System.out.println("Selecting players by position priority:\n");
        for (String position : sortedPositions) {
            System.out.println("--- " + position + " (Priority: " + positionRanks.get(position) + ") ---");

            Player selected = functions.selectBestAffordablePlayer(
                    playersByPosition.get(position),
                    budgetPerPlayer,
                    selectedPlayers);

            if (selected != null) {
                selectedPlayers.add(selected);
                totalCost += selected.cost;
                System.out.println("✓ " + selected);
            } else {
                System.out.println("✗ No affordable player found");
            }
            System.out.println();
        }

        if (selectedPlayers.size() < teamSize) {
            int needed = teamSize - selectedPlayers.size();
            System.out.println("--- Filling " + needed + " remaining spot(s) (from OF only) ---\n");

            ArrayList<Player> ofPlayers = playersByPosition.get("OF");
            if (ofPlayers == null || ofPlayers.isEmpty()) {
                System.out.println("No OF players available to fill remaining spots.");
            } else {
                
                while (selectedPlayers.size() < teamSize) {
                    Player selected = functions.selectBestAffordablePlayer(
                            ofPlayers,
                            budgetPerPlayer,
                            selectedPlayers);

                    if (selected != null) {
                        selectedPlayers.add(selected);
                        totalCost += selected.cost;
                        System.out.println(selected);
                    } else {                        
                        System.out.println("No more affordable OF players found");
                        break;
                    }
                }
            }
        }

        printFinalTeam(selectedPlayers, totalCost, budget, teamSize);
    }

    static void printFinalTeam(ArrayList<Player> team, int totalCost, int budget, int teamSize) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("FINAL TEAM");
        System.out.println("=".repeat(50));

        for (int i = 0; i < team.size(); i++) {
            Player p = team.get(i);
            System.out.println((i + 1) + ". " + p.name + " (" + p.position + ") - $" + p.cost);
        }

        System.out.println("\nTeam Stats:");
        System.out.println("  Players: " + team.size() + " / " + teamSize);
        System.out.println("  Total Cost: $" + totalCost + " / $" + budget);
        System.out.println("  Money Saved: $" + (budget - totalCost));
    }
}