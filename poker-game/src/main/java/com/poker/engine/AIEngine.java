package com.poker.engine;

import com.poker.model.Card;
import com.poker.model.Player;
import java.util.*;

/**
 * AI decision-making engine with three personality levels.
 */
public class AIEngine {

    public enum AIPersonality {
        TIGHT("Conservative"),     // plays few hands, bets cautiously
        BALANCED("Balanced"),      // moderate aggression
        AGGRESSIVE("Aggressive");  // bluffs often, raises frequently

        private final String display;
        AIPersonality(String display) { this.display = display; }
        public String getDisplay() { return display; }
    }

    public enum Action {
        FOLD, CHECK, CALL, RAISE, ALL_IN
    }

    public static class Decision {
        public final Action action;
        public final int amount;
        public final String reasoning;

        public Decision(Action action, int amount, String reasoning) {
            this.action = action;
            this.amount = amount;
            this.reasoning = reasoning;
        }
    }

    private final Random rand = new Random();
    private final AIPersonality personality;

    public AIEngine(AIPersonality personality) {
        this.personality = personality;
    }

    public Decision decide(Player player, List<Card> communityCards,
                           int currentBet, int playerCurrentBet, int pot, int minRaise) {
        List<Card> allCards = new ArrayList<>(player.getHoleCards());
        allCards.addAll(communityCards);

        double handStrength = estimateHandStrength(player.getHoleCards(), communityCards);
        int toCall = currentBet - playerCurrentBet;
        boolean canCheck = toCall <= 0;

        // Bluff chance based on personality
        double bluffChance = switch (personality) {
            case TIGHT -> 0.05;
            case BALANCED -> 0.12;
            case AGGRESSIVE -> 0.25;
        };

        boolean isBluffing = rand.nextDouble() < bluffChance && canCheck == false;

        double effectiveStrength = isBluffing ? handStrength + 0.3 : handStrength;
        effectiveStrength = Math.min(effectiveStrength, 1.0);

        // Strong hand thresholds per personality
        double raiseThreshold = switch (personality) {
            case TIGHT -> 0.75;
            case BALANCED -> 0.60;
            case AGGRESSIVE -> 0.45;
        };

        double callThreshold = switch (personality) {
            case TIGHT -> 0.45;
            case BALANCED -> 0.35;
            case AGGRESSIVE -> 0.25;
        };

        if (effectiveStrength >= raiseThreshold) {
            int raiseAmount = calculateRaiseAmount(pot, player.getChips(), minRaise, effectiveStrength);
            if (raiseAmount >= player.getChips()) {
                return new Decision(Action.ALL_IN, player.getChips(), "Strong hand - going all in!");
            }
            return new Decision(Action.RAISE, raiseAmount, "Raising with strong hand");
        }

        if (effectiveStrength >= callThreshold) {
            if (canCheck) {
                return new Decision(Action.CHECK, 0, "Checking with decent hand");
            }
            if (toCall <= player.getChips()) {
                return new Decision(Action.CALL, toCall, "Calling with decent hand");
            }
        }

        if (canCheck) {
            return new Decision(Action.CHECK, 0, "Checking with weak hand");
        }

        // Fold if weak
        return new Decision(Action.FOLD, 0, "Folding weak hand");
    }

    private double estimateHandStrength(List<Card> holeCards, List<Card> community) {
        if (holeCards.size() < 2) return 0.1;

        // Preflop: use hole card ranks and pairs
        if (community.isEmpty()) {
            return preflopStrength(holeCards);
        }

        // Postflop: evaluate current hand
        List<Card> allCards = new ArrayList<>(holeCards);
        allCards.addAll(community);
        HandEvaluator.HandResult result = HandEvaluator.evaluate(allCards);
        return handRankToStrength(result.rank);
    }

    private double preflopStrength(List<Card> holeCards) {
        Card c1 = holeCards.get(0), c2 = holeCards.get(1);
        int v1 = c1.getRank().getValue(), v2 = c2.getRank().getValue();
        boolean suited = c1.getSuit() == c2.getSuit();
        boolean paired = v1 == v2;

        int high = Math.max(v1, v2);
        int low = Math.min(v1, v2);

        if (paired) {
            if (high >= 13) return 0.85; // AA, KK, QQ
            if (high >= 10) return 0.75;
            return 0.55;
        }
        if (high == 14) {
            double base = 0.55 + (low - 2) * 0.02;
            return suited ? base + 0.05 : base;
        }
        if (high >= 12 && low >= 10) return suited ? 0.65 : 0.58;
        if (high - low <= 3) return suited ? 0.48 : 0.38;
        return suited ? 0.35 : 0.25;
    }

    private double handRankToStrength(HandEvaluator.HandRank rank) {
        return switch (rank) {
            case HIGH_CARD -> 0.15 + rand.nextDouble() * 0.1;
            case ONE_PAIR -> 0.30 + rand.nextDouble() * 0.1;
            case TWO_PAIR -> 0.50 + rand.nextDouble() * 0.08;
            case THREE_OF_A_KIND -> 0.65 + rand.nextDouble() * 0.05;
            case STRAIGHT -> 0.72 + rand.nextDouble() * 0.05;
            case FLUSH -> 0.78 + rand.nextDouble() * 0.04;
            case FULL_HOUSE -> 0.85 + rand.nextDouble() * 0.03;
            case FOUR_OF_A_KIND -> 0.93 + rand.nextDouble() * 0.03;
            case STRAIGHT_FLUSH -> 0.97;
            case ROYAL_FLUSH -> 1.0;
        };
    }

    private int calculateRaiseAmount(int pot, int chips, int minRaise, double strength) {
        double multiplier = switch (personality) {
            case TIGHT -> 0.5 + strength * 0.5;
            case BALANCED -> 0.75 + strength * 0.5;
            case AGGRESSIVE -> 1.0 + strength * 1.0;
        };
        int amount = (int) (pot * multiplier);
        amount = Math.max(amount, minRaise);
        amount = Math.min(amount, chips);
        return amount;
    }

    public AIPersonality getPersonality() { return personality; }
}
