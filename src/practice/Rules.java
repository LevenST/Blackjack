package practice;

public final class Rules {
    public final int numberOfDecks;
    public final boolean dealerHitsSoft17;
    public final boolean doubleAfterSplit;
    public final int maxHandsPerPlayer;
    public final double blackjackPayout; // 1.5 means 3:2
    public final double cutCardPenetration; // e.g. 0.75 means reshuffle around 75% used

    public Rules(
            int numberOfDecks,
            boolean dealerHitsSoft17,
            boolean doubleAfterSplit,
            int maxHandsPerPlayer,
            double blackjackPayout,
            double cutCardPenetration
    ) {
        this.numberOfDecks = numberOfDecks;
        this.dealerHitsSoft17 = dealerHitsSoft17;
        this.doubleAfterSplit = doubleAfterSplit;
        this.maxHandsPerPlayer = maxHandsPerPlayer;
        this.blackjackPayout = blackjackPayout;
        this.cutCardPenetration = cutCardPenetration;
    }

    public static Rules sixDeckHiLoDefaults() {
        // Common practice-friendly defaults:
        // - 6 decks
        // - Dealer hits soft 17 (H17)
        // - Double after split allowed
        // - Up to 4 hands (3 splits)
        // - Blackjack pays 3:2
        // - Reshuffle around 75% penetration
        return new Rules(6, true, true, 4, 1.5, 0.75);
    }
}

