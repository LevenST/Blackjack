package practice;

import java.util.ArrayList;
import java.util.List;

public final class Player {
    public final String name;
    public final boolean human;

    private int chips;
    private final List<Hand> hands = new ArrayList<>();

    public Player(String name, boolean human, int startingChips) {
        this.name = name;
        this.human = human;
        this.chips = startingChips;
    }

    public int chips() {
        return chips;
    }

    public void addChips(int delta) {
        chips += delta;
        if (chips < 0) chips = 0;
    }

    public void resetForRound() {
        hands.clear();
    }

    public List<Hand> hands() {
        return hands;
    }

    public void addHand(Hand h) {
        hands.add(h);
    }

    public void setHand(int index, Hand h) {
        hands.set(index, h);
    }

    public boolean canAfford(int amount) {
        return chips >= amount;
    }

    public boolean placeBet(int bet) {
        if (bet <= 0) return false;
        if (!canAfford(bet)) return false;
        chips -= bet;
        addHand(new Hand(bet, false));
        return true;
    }
}

