 /**
  * Represents the rank of a playing card in Blackjack.
  * Each rank has:
  * - a string used for the card image file name
  * - a numeric value used for calculating hand totals
  */
public enum Rank {
    TWO("2", 2),
    THREE("3", 3),
    FOUR("4", 4),
    FIVE("5", 5),
    SIX("6", 6),
    SEVEN("7", 7),
    EIGHT("8", 8),
    NINE("9", 9),
    TEN("10", 10),
    JACK("jack", 10),
    QUEEN("queen", 10),
    KING("king", 10),
    ACE("ace", 11); // Ace is counted as 11 by default but can be adjusted to 1 in hand logic

    private final String fileName; // Matches the card image naming convention
    private final int value; // Numerical value for hand calculations

    /**
     * Constructor for each rank.
     *
     * @param fileName the name used to find the card image
     * @param value the Blackjack value of this card
     */
    Rank(String fileName, int value) {
        this.fileName = fileName;
        this.value = value;
    }

    // Get the filename for the card image
    public String getFileName() {
        return fileName;
    }

    // Get the Blackjack value of this card
    public int getValue() {
        return value;
    }
}