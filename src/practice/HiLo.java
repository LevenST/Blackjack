package practice;

/**
 * Hi-Lo count:
 * 2-6: +1
 * 7-9:  0
 * 10-A: -1
 */
public final class HiLo {
    private HiLo() {}

    public static int value(Card c) {
        int pip = c.rank().isAce() ? 11 : c.pipValue();
        if (pip >= 2 && pip <= 6) return 1;
        if (pip >= 7 && pip <= 9) return 0;
        return -1;
    }
}

