public class Card {
    private final Rank rank;
    private final Suit suit;
    private boolean faceDown;

    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
        this.faceDown = false;
    }

    public Rank getRank() { return rank; }
    public Suit getSuit() { return suit; }
    public boolean isFaceDown() { return faceDown; }
    public void setFaceDown(boolean faceDown) { this.faceDown = faceDown; }

    /**
     * Returns the image filename for this card.
     * e.g. "ace_of_clubs.png", "king_of_diamonds.png"
     */
    public String getImageFileName() {
        return rank.getFileName() + "_of_" + suit.getName() + ".png";
    }

    @Override
    public String toString() {
        return rank.getFileName() + " of " + suit.getName();
    }
}