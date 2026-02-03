package practice;

/**
 * Simplified multi-deck basic strategy (no surrender, no insurance),
 * intended for bot autoplay + human default recommendation.
 */
public final class BasicStrategy {
    private BasicStrategy() {}

    public static Action recommend(Rules rules, Hand h, Card dealerUp, boolean canDouble, boolean canSplit) {
        int up = dealerUp.rank().isAce() ? 11 : dealerUp.pipValue();

        // Pair splitting (only exact rank pairs).
        if (canSplit && h.canSplit()) {
            Rank r = h.get(0).rank();
            switch (r) {
                case ACE:
                case EIGHT:
                    return Action.SPLIT;
                case TWO:
                case THREE:
                    if (up >= 2 && up <= 7) return Action.SPLIT;
                    break;
                case FOUR:
                    if (rules.doubleAfterSplit && (up == 5 || up == 6)) return Action.SPLIT;
                    break;
                case FIVE:
                    // never split 5s; treat as hard 10
                    break;
                case SIX:
                    if (up >= 2 && up <= 6) return Action.SPLIT;
                    break;
                case SEVEN:
                    if (up >= 2 && up <= 7) return Action.SPLIT;
                    break;
                case NINE:
                    if ((up >= 2 && up <= 6) || up == 8 || up == 9) return Action.SPLIT;
                    break;
                case TEN:
                case JACK:
                case QUEEN:
                case KING:
                    return Action.STAND;
                default:
                    break;
            }
        }

        int total = h.bestTotal();
        boolean soft = h.isSoft();

        if (soft) {
            // Soft totals
            if (total >= 19) return Action.STAND;

            if (total == 18) {
                if (canDouble && up >= 3 && up <= 6) return Action.DOUBLE;
                if (up == 2 || up == 7 || up == 8) return Action.STAND;
                return Action.HIT;
            }

            if (total == 17) {
                if (canDouble && (up >= 3 && up <= 6)) return Action.DOUBLE;
                return Action.HIT;
            }

            if (total == 16 || total == 15) {
                if (canDouble && (up >= 4 && up <= 6)) return Action.DOUBLE;
                return Action.HIT;
            }

            if (total == 14 || total == 13) {
                if (canDouble && (up == 5 || up == 6)) return Action.DOUBLE;
                return Action.HIT;
            }

            return Action.HIT;
        }

        // Hard totals
        if (total >= 17) return Action.STAND;
        if (total >= 13 && total <= 16) return (up >= 2 && up <= 6) ? Action.STAND : Action.HIT;
        if (total == 12) return (up >= 4 && up <= 6) ? Action.STAND : Action.HIT;

        if (total == 11) {
            if (canDouble) return Action.DOUBLE;
            return Action.HIT;
        }
        if (total == 10) {
            if (canDouble && up >= 2 && up <= 9) return Action.DOUBLE;
            return Action.HIT;
        }
        if (total == 9) {
            if (canDouble && up >= 3 && up <= 6) return Action.DOUBLE;
            return Action.HIT;
        }
        return Action.HIT;
    }
}

