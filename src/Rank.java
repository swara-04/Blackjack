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
    ACE("ace", 11);

    private final String fileName; // matches the card image naming convention
    private final int value;

    Rank(String fileName, int value) {
        this.fileName = fileName;
        this.value = value;
    }

    public String getFileName() {
        return fileName;
    }

    public int getValue() {
        return value;
    }
}