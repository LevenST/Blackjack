package practice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Hand {
    private final List<Card> cards = new ArrayList<>();

    public final boolean fromSplit;
    public boolean doubled = false;
    public boolean closed = false; // finished (stand, bust, blackjack paid, etc.)
    public boolean splitAcesLock = false; // after splitting aces, draw 1 card and stand

    public int bet; // in chips

    public Hand(int bet, boolean fromSplit) {
        this.bet = bet;
        this.fromSplit = fromSplit;
    }

    public List<Card> cards() {
        return Collections.unmodifiableList(cards);
    }

    public int size() {
        return cards.size();
    }

    public void add(Card c) {
        cards.add(c);
    }

    public Card get(int i) {
        return cards.get(i);
    }

    public boolean canSplit() {
        if (cards.size() != 2) return false;
        return cards.get(0).rank() == cards.get(1).rank();
    }

    public boolean isBlackjack() {
        if (fromSplit) return false; // typical rule: blackjack after split is not paid as blackjack
        return cards.size() == 2 && bestTotal() == 21;
    }

    public boolean isBust() {
        return minTotal() > 21;
    }

    public int minTotal() {
        int sum = 0;
        int aces = 0;
        for (Card c : cards) {
            if (c.rank().isAce()) aces++;
            else sum += c.pipValue();
        }
        return sum + aces; // all aces as 1
    }

    public int bestTotal() {
        int sum = 0;
        int aces = 0;
        for (Card c : cards) {
            if (c.rank().isAce()) aces++;
            else sum += c.pipValue();
        }
        if (aces == 0) return sum;
        int withOneAceAs11 = sum + 11 + (aces - 1);
        if (withOneAceAs11 <= 21) return withOneAceAs11;
        return sum + aces;
    }

    public boolean isSoft() {
        int sum = 0;
        int aces = 0;
        for (Card c : cards) {
            if (c.rank().isAce()) aces++;
            else sum += c.pipValue();
        }
        if (aces == 0) return false;
        int withOneAceAs11 = sum + 11 + (aces - 1);
        return withOneAceAs11 <= 21;
    }

    public String renderCards() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(cards.get(i).coloredShortName());
        }
        return sb.toString();
    }

    public String renderCardsHiddenIndex(int hiddenIndex) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            if (i > 0) sb.append(" ");
            if (i == hiddenIndex) sb.append(Ansi.wrap(Ansi.GRAY, "??"));
            else sb.append(cards.get(i).coloredShortName());
        }
        return sb.toString();
    }
}

