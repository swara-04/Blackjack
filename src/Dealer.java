public class Dealer {
    private final Hand hand = new Hand(0);

    public Hand getHand() {
        return hand;
    }

    public void reset() {
        hand.getCards().clear();
        hand.setStood(false);
    }

    /**
     * Casino rule: dealer must hit on soft 17 and any value below 17.
     */
    public boolean shouldHit() {
        int value = hand.getValue();
        if (value < 17) return true;
        if (value == 17 && hand.isSoft()) return true; // hits soft 17
        return false;
    }

    public void reveal() {
        hand.revealAll();
    }
}