package practice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class Shoe {
    private final Rules rules;
    private final Random rng;

    private final List<Card> cards = new ArrayList<>();
    private int nextIndex = 0;

    private int runningCount = 0; // based on exposed cards only
    private int cutCardIndex = 0; // when nextIndex reaches this, we reshuffle before next round

    public Shoe(Rules rules, Random rng) {
        this.rules = rules;
        this.rng = rng;
        reshuffle();
    }

    public void reshuffle() {
        cards.clear();
        for (int d = 0; d < rules.numberOfDecks; d++) {
            for (Suit s : Suit.values()) {
                for (Rank r : Rank.values()) {
                    cards.add(new Card(s, r));
                }
            }
        }
        Collections.shuffle(cards, rng);
        nextIndex = 0;
        runningCount = 0;

        int total = cards.size();
        int usedBeforeShuffle = (int) Math.floor(total * rules.cutCardPenetration);
        // Reshuffle once we've *used* this many cards (i.e. nextIndex >= usedBeforeShuffle)
        cutCardIndex = Math.max(1, Math.min(total - 1, usedBeforeShuffle));
    }

    public boolean shouldReshuffleBeforeNextRound() {
        return nextIndex >= cutCardIndex;
    }

    public int cardsRemaining() {
        return cards.size() - nextIndex;
    }

    public double decksRemaining() {
        return cardsRemaining() / 52.0;
    }

    public int runningCount() {
        return runningCount;
    }

    public double trueCount() {
        double decks = Math.max(0.25, decksRemaining());
        return runningCount / decks;
    }

    public Card dealFaceUp() {
        Card c = dealRaw();
        observe(c);
        return c;
    }

    public Card dealFaceDown() {
        return dealRaw();
    }

    public void reveal(Card c) {
        observe(c);
    }

    private Card dealRaw() {
        if (nextIndex >= cards.size()) {
            reshuffle();
        }
        return cards.get(nextIndex++);
    }

    private void observe(Card c) {
        runningCount += HiLo.value(c);
    }
}

