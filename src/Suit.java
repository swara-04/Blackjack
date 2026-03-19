// Represents the suit of a card
// Esch suit has a name used for the card image file 
public enum Suit {
    CLUBS("clubs"),
    DIAMONDS("diamonds"),
    HEARTS("hearts"),
    SPADES("spades");

    private final String name; // Name used to match the card image naming convention

     /**
     * Constructor for the suit.
     * @param name Name of the suit (matches image file or display name)
     */
    Suit(String name) {
        this.name = name;
    }

    // Get the name of suit
    public String getName() {
        return name;
    }
}