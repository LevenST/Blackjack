package practice;

public enum Suit {
    CLUBS("♣", false),
    SPADES("♠", false),
    HEARTS("♥", true),
    DIAMONDS("♦", true);

    private final String symbol;
    private final boolean red;

    Suit(String symbol, boolean red) {
        this.symbol = symbol;
        this.red = red;
    }

    public String symbol() {
        return symbol;
    }

    public boolean isRed() {
        return red;
    }
}

