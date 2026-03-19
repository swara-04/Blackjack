// Represents a single playing card with a rank and suit.
public class Card {
    private final Rank rank; // Value of card (2-10, Jack, Queen, King, Ace)
    private final Suit suit; // Suit of card (Hearts, Diamonds, Clubs, Spades)
    private boolean faceDown; // Whether the card is face down (hidden) or face up (visible)

    // Creates a new card with a given rank and suit, initially face up
    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
        this.faceDown = false; // Cards are face up by default
    }

    // Basic getters
    public Rank getRank() { return rank; }
    public Suit getSuit() { return suit; }

    // Checks if the card is face down
    public boolean isFaceDown() { return faceDown; }

    // Flips the card face down or face up
    public void setFaceDown(boolean faceDown) { this.faceDown = faceDown; }

    // Returns the image filename for this card using the naming convention
    public String getImageFileName() {
        return rank.getFileName() + "_of_" + suit.getName() + ".png";
    }

    // Returns a readable version of the card
    // Can be useful for debugging or console output
    @Override
    public String toString() {
        return rank.getFileName() + " of " + suit.getName();
    }
}