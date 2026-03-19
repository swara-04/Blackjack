// Represents the dealer in the game
// Manages the dealer's hand and implements the casino rules for hitting and standing
public class Dealer {

    // Dealer always has a hand to play with
    // It starts empty and is reset each round
    private final Hand hand = new Hand(0);

    // Access the dealer's hand
    public Hand getHand() {
        return hand;
    }

    // Reset the dealer's hand for a new round
    public void reset() {
        hand.getCards().clear(); // Remove all cards from previous round
        hand.setStood(false); // Dealer is active again
    }

    /**
     * Determines whether the dealer should hit according to casino rules:
     * - Must hit on any total below 17
     * - Must hit on soft 17 (a 17 containing an Ace counted as 11)
     */
    public boolean shouldHit() {
        int value = hand.getValue();
        if (value < 17) return true; // Alwyas hit under 17
        if (value == 17 && hand.isSoft()) return true; // hits soft 17
        return false;
    }

    // Revers all cards in the dealer's hand to face up 
    // Used at end of round
    public void reveal() {
        hand.revealAll();
    }
}