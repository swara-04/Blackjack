import java.util.ArrayList;
import java.util.List;

public class Player {
    private final String name;
    private int chips;
    private final List<Hand> hands = new ArrayList<>();

    public Player(String name, int chips) {
        this.name = name;
        this.chips = chips;
    }

    public String getName() { return name; }
    public int getChips() { return chips; }
    public void setChips(int chips) { this.chips = chips; }
    public void addChips(int amount) { this.chips += amount; }
    public void subtractChips(int amount) { this.chips -= amount; }

    public List<Hand> getHands() { return hands; }

    public void reset() {
        hands.clear();
    }

    public Hand addHand(int bet) {
        Hand h = new Hand(bet);
        hands.add(h);
        return h;
    }
}