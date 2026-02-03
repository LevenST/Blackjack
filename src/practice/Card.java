package practice;

public final class Card {
    private final Suit suit;
    private final Rank rank;

    public Card(Suit suit, Rank rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public Suit suit() {
        return suit;
    }

    public Rank rank() {
        return rank;
    }

    public int pipValue() {
        return rank.pipValue();
    }

    public String shortName() {
        return rank.label() + suit.symbol();
    }

    public String coloredShortName() {
        String s = shortName();
        return suit.isRed() ? Ansi.wrap(Ansi.RED, s) : s;
    }
}

