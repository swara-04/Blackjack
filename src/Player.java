import java.util.ArrayList;
import java.util.List;

// Represents a player in the game
// Tracks the players name, chip count, and their current hands in play
public class Player {
    private final String name; // Player name
    private int chips; // Player's current chip count
    private final List<Hand> hands = new ArrayList<>(); // Hands the player is currently holding

    // Create a player with a name and starting chips
    public Player(String name, int chips) {
        this.name = name;
        this.chips = chips;
    }

    // Basic getters and setters
    public String getName() { return name; }
    public int getChips() { return chips; }
    public void setChips(int chips) { this.chips = chips; }
    // Add or remove chips when betting or winnig
    public void addChips(int amount) { this.chips += amount; }
    public void subtractChips(int amount) { this.chips -= amount; }

    // Hand management
    public List<Hand> getHands() { return hands; }

    // Clear all hands at the end of a round
    public void reset() {
        hands.clear();
    }

    // Add a new hand for this player with a specified bet amount
    // Returns the hand so it can be modified immediately after creation
    public Hand addHand(int bet) {
        Hand h = new Hand(bet);
        hands.add(h);
        return h;
    }
}