package src;

import java.util.ArrayList;
import java.util.HashMap;

public class functions {
    
    // Sort positions by their rank value
    public static ArrayList<String> sortPositionsByRank(HashMap<String, Integer> positionRanks) {
        ArrayList<String> positions = new ArrayList<>(positionRanks.keySet());
        
        positions.sort((pos1, pos2) -> positionRanks.get(pos1) - positionRanks.get(pos2));
        
        return positions;
    }
    
    // Group players by their position
    public static HashMap<String, ArrayList<Player>> groupPlayersByPosition(HashMap<String, Player> players) {
        HashMap<String, ArrayList<Player>> grouped = new HashMap<>();
        
        for (Player player : players.values()) {
            // If this position doesn't exist in our map yet, create a new list
            if (!grouped.containsKey(player.position)) {
                grouped.put(player.position, new ArrayList<>());
            }
            // Add player to their position's list
            grouped.get(player.position).add(player);
        }
        
        return grouped;
    }
    
    // Sort players within each position by their position rank
    public static void sortPlayersInEachPosition(HashMap<String, ArrayList<Player>> playersByPosition) {
        for (String position : playersByPosition.keySet()) {
            ArrayList<Player> posPlayers = playersByPosition.get(position);
            posPlayers.sort((p1, p2) -> p1.overallRank - p2.overallRank);
        }
    }
    
    // Select best player from a position within budget
    public static Player selectBestAffordablePlayer(ArrayList<Player> positionPlayers, int budgetPerPlayer, ArrayList<Player> alreadySelected) {
        for (Player player : positionPlayers) {
            // Skip if already selected
            if (alreadySelected.contains(player)) {
                continue;
            }
            // Return first affordable player (list is sorted, so this is the best)
            if (player.cost <= budgetPerPlayer) {
                return player;
            }
        }
        return null; // No affordable player found
    }
}
