// used to store the cards in the hand
import java.util.ArrayList;
import java.util.List;

// Represents a player's or dealer's hand in the game
// Tracks cards, bet amount, and actions like standing, doubling, and surrendering
public class Hand {
    // Cards in this hand
    private final List<Card> cards = new ArrayList<>();
     // Current bet amount for this hand
    private int bet;
    // True if player has chosen to stand
    // Stop taking cards
    private boolean stood;
    // True if player doubled down 
    // Doubled bet and took exactly one more card
    private boolean doubled; 
    // True if player surrendered
    // Forfeited half bet and ended hand immediately
    private boolean surrendered;

    // Create a hand with an initial bet amount
    public Hand(int bet) {
        this.bet = bet;
    }

    // Add a card to this hand
    public void addCard(Card card) {
        cards.add(card);
    }

    // Access the cards in this hand
    public List<Card> getCards() {
        return cards;
    }

    // Get/set the bet amount for this hand
    public int getBet() { return bet; }
    public void setBet(int bet) { this.bet = bet; }

    // Check if the hand has stood
    public boolean isStood() { return stood; }
    public void setStood(boolean stood) { this.stood = stood; }

    // CHeck/set whether the hand was doubled
    public boolean isDoubled() { return doubled; }
    public void setDoubled(boolean doubled) { this.doubled = doubled; }

    // Check/set whether the hand was surrendered
    public boolean isSurrendered() { return surrendered; }
    public void setSurrendered(boolean surrendered) { this.surrendered = surrendered; }

    /**
     * Calculates the total value of the hand.
     * - Aces count as 11 by default but drop to 1 if total exceeds 21.
     * - Only counts cards that are face up.
     */
    public int getValue() {
        int total = 0;
        int aces = 0;
        for (Card c : cards) {
            if (c.isFaceDown()) continue; // Ignore face down cards
            total += c.getRank().getValue();
            if (c.getRank() == Rank.ACE) aces++;
        }
        // Adjust aces from 11 to 1 as needed to avoid busting
        while (total > 21 && aces-- > 0) {
            total -= 10;
        }
        return total;
    }

    // Returns true if the hand's value exceeds 21
    // Indicattes a bust
    public boolean isBust() {
        return getValue() > 21;
    }

    // Returns true if the hand is a blackjack which is exactly 2 cards totaling 21
    public boolean isBlackjack() {
        return cards.size() == 2 && getValue() == 21;
    }

    // A soft hand contains an Ace currently counting as 11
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

    // Can be split if exactly 2 cards of the same rank
    public boolean canSplit() {
        return cards.size() == 2 && cards.get(0).getRank() == cards.get(1).getRank();
    }

    // Can double if exactly 2 cards and player has enough chips to double the bet
    public boolean canDouble() {
        return cards.size() == 2;
    }

    // Reveal all cards in this hand by setting them face up
    // Used at end of round for dealer's hand
    public void revealAll() {
        cards.forEach(c -> c.setFaceDown(false));
    }
}