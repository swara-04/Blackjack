import java.util.ArrayList;
import java.util.List;

public class Hand {
    private final List<Card> cards = new ArrayList<>();
    private int bet;
    private boolean stood;
    private boolean doubled;
    private boolean surrendered;

    public Hand(int bet) {
        this.bet = bet;
    }

    public void addCard(Card card) {
        cards.add(card);
    }

    public List<Card> getCards() {
        return cards;
    }

    public int getBet() { return bet; }
    public void setBet(int bet) { this.bet = bet; }

    public boolean isStood() { return stood; }
    public void setStood(boolean stood) { this.stood = stood; }

    public boolean isDoubled() { return doubled; }
    public void setDoubled(boolean doubled) { this.doubled = doubled; }

    public boolean isSurrendered() { return surrendered; }
    public void setSurrendered(boolean surrendered) { this.surrendered = surrendered; }

    /**
     * Returns the best hand value <= 21, or the lowest bust value.
     * Aces count as 11 and fold down to 1 if busting.
     */
    public int getValue() {
        int total = 0;
        int aces = 0;
        for (Card c : cards) {
            if (c.isFaceDown()) continue;
            total += c.getRank().getValue();
            if (c.getRank() == Rank.ACE) aces++;
        }
        while (total > 21 && aces-- > 0) {
            total -= 10;
        }
        return total;
    }

    public boolean isBust() {
        return getValue() > 21;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && getValue() == 21;
    }

    /** A soft hand contains an Ace currently counting as 11. */
    public boolean isSoft() {
        int total = 0, aces = 0;
        for (Card c : cards) {
            if (!c.isFaceDown()) {
                total += c.getRank().getValue();
                if (c.getRank() == Rank.ACE) aces++;
            }
        }
        return aces > 0 && total <= 21;
    }

    public boolean canSplit() {
        return cards.size() == 2 && cards.get(0).getRank() == cards.get(1).getRank();
    }

    public boolean canDouble() {
        return cards.size() == 2;
    }

    public void revealAll() {
        cards.forEach(c -> c.setFaceDown(false));
    }
}