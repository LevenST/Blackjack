package practice;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public final class BlackjackPractice {
    private final Rules rules;
    private final Shoe shoe;
    private final Scanner in;

    private final List<Player> players = new ArrayList<>();
    private int userIndex = 0;
    private int defaultBet = 10;

    public static void main(String[] args) {
        new BlackjackPractice().run();
    }

    public BlackjackPractice() {
        this.rules = Rules.sixDeckHiLoDefaults();
        this.shoe = new Shoe(rules, new Random());
        this.in = new Scanner(System.in);

        // 5 players total: user + 4 bots. Dealer is separate.
        players.add(new Player("你", true, 1000));
        players.add(new Player("Bot-1", false, 1000));
        players.add(new Player("Bot-2", false, 1000));
        players.add(new Player("Bot-3", false, 1000));
        players.add(new Player("Bot-4", false, 1000));
        userIndex = 0;
    }

    public void run() {
        println(Ansi.BOLD + "Blackjack 计牌练习（Hi-Lo，6 副牌鞋）" + Ansi.RESET);
        println(Ansi.DIM + "快捷键：h 要牌 / s 停牌 / d 加倍 / p 分牌 / c 查看当前计数 / q 退出；回车=采用推荐动作" + Ansi.RESET);
        println(Ansi.DIM + "说明：默认不显示 running/true count（方便练习），你可在行动时按 c 临时查看；每局结束会给你对答案。" + Ansi.RESET);
        println("");

        while (true) {
            if (players.get(userIndex).chips() <= 0) {
                println(Ansi.wrap(Ansi.RED, "你已经破产，游戏结束。"));
                return;
            }

            if (shoe.shouldReshuffleBeforeNextRound()) {
                println(Ansi.wrap(Ansi.YELLOW, "\n--- 触发切牌位置：重新洗牌（running count 重置）---\n"));
                shoe.reshuffle();
            }

            // Reset
            for (Player p : players) p.resetForRound();
            Hand dealer = new Hand(0, false);
            Card dealerHole = null;

            // Bets
            renderChipStatus();
            if (!collectBets()) return;

            // Initial deal: player -> dealer up -> player -> dealer hole (face down)
            for (Player p : players) {
                if (!p.hands().isEmpty()) p.hands().get(0).add(shoe.dealFaceUp());
            }
            dealer.add(shoe.dealFaceUp());
            for (Player p : players) {
                if (!p.hands().isEmpty()) p.hands().get(0).add(shoe.dealFaceUp());
            }
            dealerHole = shoe.dealFaceDown();
            dealer.add(dealerHole);

            Card dealerUp = dealer.get(0);

            println("\n" + Ansi.BOLD + "发牌完成" + Ansi.RESET);
            renderTable(dealer, true);

            // Dealer peek for blackjack (does not reveal unless blackjack)
            boolean dealerHasBlackjack = hasDealerBlackjack(dealerUp, dealerHole);
            boolean dealerChecked = (dealerUp.pipValue() == 10) || dealerUp.rank().isAce();

            if (dealerChecked && dealerHasBlackjack) {
                shoe.reveal(dealerHole);
                println(Ansi.wrap(Ansi.RED, "\n庄家 BlackJack！"));
                renderTable(dealer, false);
                resolveRound(dealer, true);
                if (!endOfRoundPrompt()) return;
                continue;
            }

            // Pay out player blackjacks immediately (only if dealer not blackjack)
            for (Player p : players) {
                for (Hand h : p.hands()) {
                    if (h.isBlackjack()) {
                        h.closed = true;
                        int win = (int) Math.floor(h.bet * rules.blackjackPayout);
                        p.addChips(h.bet + win);
                    }
                }
            }

            // Player turns (including bots)
            for (int i = 0; i < players.size(); i++) {
                Player p = players.get(i);
                if (!playPlayerTurns(p, dealerUp)) return;
            }

            // Dealer turn (dealer may skip drawing if everyone busted, but we still reveal hole for practice)
            println("\n" + Ansi.BOLD + "庄家回合" + Ansi.RESET);
            shoe.reveal(dealerHole);
            boolean anyLiveHand = false;
            for (Player p : players) {
                for (Hand h : p.hands()) {
                    if (!h.isBust() && !h.isBlackjack()) {
                        anyLiveHand = true;
                        break;
                    }
                }
                if (anyLiveHand) break;
            }
            if (anyLiveHand) {
                while (dealerShouldHit(dealer)) {
                    dealer.add(shoe.dealFaceUp());
                }
            }
            renderTable(dealer, false);

            // Resolve
            resolveRound(dealer, false);

            if (!endOfRoundPrompt()) return;
        }
    }

    private void renderChipStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append(Ansi.DIM).append("筹码：").append(Ansi.RESET);
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (i > 0) sb.append("  ");
            sb.append(p.name).append("=").append(p.chips());
        }
        println(sb.toString());
    }

    private boolean collectBets() {
        // user bet
        Player user = players.get(userIndex);
        while (true) {
            print(Ansi.DIM + "你的下注（回车=" + defaultBet + "，或输入数字，q 退出）> " + Ansi.RESET);
            String s = in.nextLine();
            if (s == null) return false;
            String t = s.trim().toLowerCase();
            if (t.equals("q")) return false;
            int bet = defaultBet;
            if (!t.isEmpty()) {
                try {
                    bet = Integer.parseInt(t);
                } catch (NumberFormatException e) {
                    println(Ansi.wrap(Ansi.RED, "请输入有效数字。"));
                    continue;
                }
            }
            if (bet <= 0) {
                println(Ansi.wrap(Ansi.RED, "下注必须 > 0。"));
                continue;
            }
            if (!user.placeBet(bet)) {
                println(Ansi.wrap(Ansi.RED, "筹码不足，无法下注该金额。"));
                continue;
            }
            defaultBet = bet;
            break;
        }

        // bot bets (flat bet)
        for (int i = 0; i < players.size(); i++) {
            if (i == userIndex) continue;
            Player bot = players.get(i);
            int bet = Math.min(defaultBet, Math.max(1, bot.chips() / 20)); // mild scaling to avoid bankrupting too fast
            if (bet <= 0) bet = 1;
            if (!bot.placeBet(Math.min(bet, bot.chips()))) {
                // if a bot is broke, just skip this bot for the round
                bot.resetForRound();
            }
        }
        return true;
    }

    private boolean playPlayerTurns(Player p, Card dealerUp) {
        if (p.hands().isEmpty()) return true;
        println("\n" + Ansi.BOLD + p.name + " 回合" + Ansi.RESET);

        // Iterate hands; split can add new hands during the loop
        for (int handIndex = 0; handIndex < p.hands().size(); handIndex++) {
            Hand h = p.hands().get(handIndex);
            if (h.closed) continue;

            while (!h.closed) {
                if (h.isBust()) {
                    h.closed = true;
                    break;
                }
                if (h.splitAcesLock && h.size() >= 2) {
                    h.closed = true;
                    break;
                }
                if (h.size() >= 2 && h.bestTotal() == 21) {
                    // not blackjack (split hand), still can stand automatically
                    h.closed = true;
                    break;
                }

                boolean isFirstDecision = (h.size() == 2);
                boolean canDouble = isFirstDecision && (!h.fromSplit || rules.doubleAfterSplit) && p.canAfford(h.bet);
                boolean canSplit = isFirstDecision && h.canSplit() && p.canAfford(h.bet) && (p.hands().size() < rules.maxHandsPerPlayer);

                Action rec = BasicStrategy.recommend(rules, h, dealerUp, canDouble, canSplit);
                Action act;
                if (p.human) {
                    act = promptHumanAction(p, h, dealerUp, rec, canDouble, canSplit);
                    if (act == Action.QUIT) return false;
                    if (act == Action.SHOW_COUNT) {
                        showCount();
                        continue;
                    }
                } else {
                    act = sanitizeBotAction(rec, canDouble, canSplit);
                }

                if (act == Action.SPLIT) {
                    doSplit(p, handIndex);
                    // after split, continue the current hand (now has 1 card + will be dealt)
                    continue;
                }
                if (act == Action.DOUBLE) {
                    doDouble(p, h);
                    h.closed = true;
                    continue;
                }
                if (act == Action.HIT) {
                    h.add(shoe.dealFaceUp());
                    continue;
                }
                if (act == Action.STAND) {
                    h.closed = true;
                    continue;
                }
            }
        }
        return true;
    }

    private Action sanitizeBotAction(Action rec, boolean canDouble, boolean canSplit) {
        if (rec == Action.DOUBLE && !canDouble) return Action.HIT;
        if (rec == Action.SPLIT && !canSplit) return Action.HIT;
        return rec;
    }

    private Action promptHumanAction(Player p, Hand h, Card dealerUp, Action rec, boolean canDouble, boolean canSplit) {
        println(Ansi.DIM + "庄家明牌：" + dealerUp.coloredShortName() + Ansi.RESET);
        println("你的手牌：" + h.renderCards() + Ansi.DIM + "  (点数 " + h.bestTotal() + (h.isSoft() ? " soft" : "") + ", 注 " + h.bet + ")" + Ansi.RESET);

        StringBuilder options = new StringBuilder();
        options.append("可选：").append("h").append("/").append("s");
        if (canDouble) options.append("/d");
        if (canSplit) options.append("/p");
        options.append("/c/q");

        println(Ansi.DIM + options + "；推荐=" + rec.key() + "（回车采用）" + Ansi.RESET);
        while (true) {
            print("> ");
            String s = in.nextLine();
            Action a = Action.fromInput(s);
            if (a == null) a = rec; // enter => recommendation

            if (a == Action.DOUBLE && !canDouble) {
                println(Ansi.wrap(Ansi.RED, "当前不能加倍（需要两张牌且筹码足够）。"));
                continue;
            }
            if (a == Action.SPLIT && !canSplit) {
                println(Ansi.wrap(Ansi.RED, "当前不能分牌（需要对子、未超分牌上限、且筹码足够）。"));
                continue;
            }
            if (a == Action.HIT || a == Action.STAND || a == Action.DOUBLE || a == Action.SPLIT || a == Action.SHOW_COUNT || a == Action.QUIT) {
                return a;
            }
            println(Ansi.wrap(Ansi.RED, "无效输入。"));
        }
    }

    private void doDouble(Player p, Hand h) {
        // take additional bet
        p.addChips(-h.bet);
        h.bet *= 2;
        h.doubled = true;
        h.add(shoe.dealFaceUp());
        if (p.human) {
            println(Ansi.wrap(Ansi.CYAN, "加倍！补一张牌后停牌。"));
            println("你的手牌：" + h.renderCards() + Ansi.DIM + "  (点数 " + h.bestTotal() + ", 注 " + h.bet + ")" + Ansi.RESET);
        }
    }

    private void doSplit(Player p, int handIndex) {
        Hand h = p.hands().get(handIndex);
        // take additional bet for the new hand
        p.addChips(-h.bet);

        Card c0 = h.get(0);
        Card c1 = h.get(1);

        // current hand keeps first card; new hand gets second card
        Hand h2 = new Hand(h.bet, true);
        h2.add(c1);
        h2.bet = h.bet;

        Hand newH1 = new Hand(h.bet, true);
        newH1.add(c0);
        p.setHand(handIndex, newH1);
        p.addHand(h2);

        boolean splittingAces = c0.rank().isAce();
        if (splittingAces) {
            newH1.splitAcesLock = true;
            h2.splitAcesLock = true;
        }

        // Deal one card to each split hand (face up)
        newH1.add(shoe.dealFaceUp());
        h2.add(shoe.dealFaceUp());

        if (p.human) {
            println(Ansi.wrap(Ansi.CYAN, "分牌！"));
            println(Ansi.DIM + "分牌后手牌-1：" + newH1.renderCards() + "  (点数 " + newH1.bestTotal() + ", 注 " + newH1.bet + ")" + Ansi.RESET);
            println(Ansi.DIM + "分牌后手牌-2：" + h2.renderCards() + "  (点数 " + h2.bestTotal() + ", 注 " + h2.bet + ")" + Ansi.RESET);
            if (splittingAces) {
                println(Ansi.wrap(Ansi.YELLOW, "提示：分 A 通常每手仅补 1 张牌然后停牌（本工具按此规则）。"));
            }
        }
    }

    private boolean dealerShouldHit(Hand dealer) {
        int total = dealer.bestTotal();
        if (total < 17) return true;
        if (total > 17) return false;
        // total == 17
        return rules.dealerHitsSoft17 && dealer.isSoft();
    }

    private boolean hasDealerBlackjack(Card up, Card hole) {
        int upVal = up.rank().isAce() ? 11 : up.pipValue();
        int holeVal = hole.rank().isAce() ? 11 : hole.pipValue();
        return (upVal == 11 && holeVal == 10) || (upVal == 10 && holeVal == 11);
    }

    private void resolveRound(Hand dealer, boolean dealerBlackjack) {
        int dealerTotal = dealer.bestTotal();
        boolean dealerBust = dealer.isBust();

        println("\n" + Ansi.BOLD + "结算" + Ansi.RESET);
        for (Player p : players) {
            if (p.hands().isEmpty()) continue;
            for (int i = 0; i < p.hands().size(); i++) {
                Hand h = p.hands().get(i);
                String prefix = p.name + (p.hands().size() > 1 ? ("[手" + (i + 1) + "]") : "");

                String handDesc = h.renderCards() + " (" + h.bestTotal() + (h.isSoft() ? " soft" : "") + ")";

                if (h.isBlackjack() && !dealerBlackjack) {
                    // already paid earlier
                    println(Ansi.wrap(Ansi.GREEN, prefix + " BlackJack  赢") + Ansi.DIM + "  " + handDesc + Ansi.RESET);
                    continue;
                }

                if (dealerBlackjack) {
                    if (h.isBlackjack()) {
                        // push: return bet
                        p.addChips(h.bet);
                        println(Ansi.wrap(Ansi.YELLOW, prefix + " 平局（双方 BJ）") + Ansi.DIM + "  " + handDesc + Ansi.RESET);
                    } else {
                        println(Ansi.wrap(Ansi.RED, prefix + " 输（庄家 BJ）") + Ansi.DIM + "  " + handDesc + Ansi.RESET);
                    }
                    continue;
                }

                if (h.isBust()) {
                    println(Ansi.wrap(Ansi.RED, prefix + " 爆牌 输") + Ansi.DIM + "  " + handDesc + Ansi.RESET);
                    continue;
                }

                if (dealerBust) {
                    p.addChips(h.bet * 2);
                    println(Ansi.wrap(Ansi.GREEN, prefix + " 赢（庄家爆牌）") + Ansi.DIM + "  " + handDesc + Ansi.RESET);
                    continue;
                }

                int playerTotal = h.bestTotal();
                if (playerTotal > dealerTotal) {
                    p.addChips(h.bet * 2);
                    println(Ansi.wrap(Ansi.GREEN, prefix + " 赢") + Ansi.DIM + "  " + handDesc + "  vs 庄家 " + dealerTotal + Ansi.RESET);
                } else if (playerTotal < dealerTotal) {
                    println(Ansi.wrap(Ansi.RED, prefix + " 输") + Ansi.DIM + "  " + handDesc + "  vs 庄家 " + dealerTotal + Ansi.RESET);
                } else {
                    p.addChips(h.bet);
                    println(Ansi.wrap(Ansi.YELLOW, prefix + " 平局") + Ansi.DIM + "  " + handDesc + "  vs 庄家 " + dealerTotal + Ansi.RESET);
                }
            }
        }
    }

    private void renderTable(Hand dealer, boolean hideHole) {
        String dealerCards = hideHole ? dealer.renderCardsHiddenIndex(1) : dealer.renderCards();
        String dealerLine = "庄家：" + dealerCards + (hideHole ? "" : (Ansi.DIM + "  (点数 " + dealer.bestTotal() + (dealer.isSoft() ? " soft" : "") + ")" + Ansi.RESET));
        println(dealerLine);
        for (Player p : players) {
            if (p.hands().isEmpty()) continue;
            StringBuilder sb = new StringBuilder();
            sb.append(p.name).append("：");
            for (int i = 0; i < p.hands().size(); i++) {
                Hand h = p.hands().get(i);
                if (i > 0) sb.append("  |  ");
                sb.append(h.renderCards())
                        .append(Ansi.DIM)
                        .append(" (").append(h.bestTotal()).append(h.isSoft() ? " soft" : "").append(", 注 ").append(h.bet).append(")")
                        .append(Ansi.RESET);
            }
            println(sb.toString());
        }
    }

    private void showCount() {
        int rc = shoe.runningCount();
        double tc = shoe.trueCount();
        String line = "Running Count=" + rc + "，True Count≈" + String.format("%.2f", tc) + "，剩余牌≈" + String.format("%.2f", shoe.decksRemaining()) + " 副";
        println(Ansi.wrap(Ansi.MAGENTA, line));
    }

    private boolean endOfRoundPrompt() {
        // Optional self-check: user enters their perceived running count
        println("");
        print(Ansi.DIM + "（可选）你认为当前 Running Count 是多少？回车跳过 > " + Ansi.RESET);
        String guess = in.nextLine();
        if (guess != null && !guess.trim().isEmpty()) {
            try {
                int g = Integer.parseInt(guess.trim());
                int rc = shoe.runningCount();
                int diff = rc - g;
                if (diff == 0) println(Ansi.wrap(Ansi.GREEN, "正确！"));
                else println(Ansi.wrap(Ansi.YELLOW, "差 " + diff + "（你的 " + g + "，实际 " + rc + "）"));
            } catch (NumberFormatException ignored) {
                println(Ansi.wrap(Ansi.YELLOW, "已跳过（不是数字）。"));
            }
        }

        showCount();
        renderChipStatus();
        print(Ansi.DIM + "回车继续下一局，或输入 q 退出 > " + Ansi.RESET);
        String s = in.nextLine();
        return !(s != null && s.trim().equalsIgnoreCase("q"));
    }

    private void println(String s) {
        System.out.println(s);
    }

    private void print(String s) {
        System.out.print(s);
    }
}

