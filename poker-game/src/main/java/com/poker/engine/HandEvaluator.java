package com.poker.engine;

import com.poker.model.Card;
import java.util.*;

/**
 * Evaluates the best 5-card hand from 7 cards (2 hole + 5 community).
 */
public class HandEvaluator {

    public enum HandRank {
        HIGH_CARD(0, "High Card"),
        ONE_PAIR(1, "One Pair"),
        TWO_PAIR(2, "Two Pair"),
        THREE_OF_A_KIND(3, "Three of a Kind"),
        STRAIGHT(4, "Straight"),
        FLUSH(5, "Flush"),
        FULL_HOUSE(6, "Full House"),
        FOUR_OF_A_KIND(7, "Four of a Kind"),
        STRAIGHT_FLUSH(8, "Straight Flush"),
        ROYAL_FLUSH(9, "Royal Flush");

        private final int value;
        private final String displayName;

        HandRank(int value, String displayName) {
            this.value = value;
            this.displayName = displayName;
        }

        public int getValue() { return value; }
        public String getDisplayName() { return displayName; }
    }

    public static class HandResult implements Comparable<HandResult> {
        public final HandRank rank;
        public final List<Integer> tiebreakers;
        public final List<Card> bestHand;

        public HandResult(HandRank rank, List<Integer> tiebreakers, List<Card> bestHand) {
            this.rank = rank;
            this.tiebreakers = tiebreakers;
            this.bestHand = bestHand;
        }

        @Override
        public int compareTo(HandResult other) {
            int rankCmp = Integer.compare(this.rank.getValue(), other.rank.getValue());
            if (rankCmp != 0) return rankCmp;
            for (int i = 0; i < Math.min(tiebreakers.size(), other.tiebreakers.size()); i++) {
                int cmp = Integer.compare(tiebreakers.get(i), other.tiebreakers.get(i));
                if (cmp != 0) return cmp;
            }
            return 0;
        }

        public String getDescription() {
            return rank.getDisplayName();
        }
    }

    /**
     * Evaluates the best hand from all combinations of the given cards.
     */
    public static HandResult evaluate(List<Card> cards) {
        if (cards.size() < 5) {
            return evaluateFiveCards(cards);
        }

        HandResult best = null;
        List<List<Card>> combos = combinations(cards, 5);
        for (List<Card> combo : combos) {
            HandResult result = evaluateFiveCards(combo);
            if (best == null || result.compareTo(best) > 0) {
                best = result;
            }
        }
        return best;
    }

    private static HandResult evaluateFiveCards(List<Card> cards) {
        List<Card> sorted = new ArrayList<>(cards);
        sorted.sort((a, b) -> Integer.compare(b.getRank().getValue(), a.getRank().getValue()));

        boolean flush = isFlush(sorted);
        boolean straight = isStraight(sorted);
        Map<Integer, Integer> counts = getRankCounts(sorted);
        List<Integer> groups = getGroupsSorted(counts);

        if (flush && straight) {
            int high = sorted.get(0).getRank().getValue();
            HandRank rank = (high == 14) ? HandRank.ROYAL_FLUSH : HandRank.STRAIGHT_FLUSH;
            return new HandResult(rank, Collections.singletonList(high), sorted);
        }
        if (groups.get(0) == 4) {
            return new HandResult(HandRank.FOUR_OF_A_KIND, getTiebreakers(counts, sorted), sorted);
        }
        if (groups.get(0) == 3 && groups.get(1) == 2) {
            return new HandResult(HandRank.FULL_HOUSE, getTiebreakers(counts, sorted), sorted);
        }
        if (flush) {
            List<Integer> tb = new ArrayList<>();
            for (Card c : sorted) tb.add(c.getRank().getValue());
            return new HandResult(HandRank.FLUSH, tb, sorted);
        }
        if (straight) {
            return new HandResult(HandRank.STRAIGHT,
                    Collections.singletonList(sorted.get(0).getRank().getValue()), sorted);
        }
        if (groups.get(0) == 3) {
            return new HandResult(HandRank.THREE_OF_A_KIND, getTiebreakers(counts, sorted), sorted);
        }
        if (groups.get(0) == 2 && groups.get(1) == 2) {
            return new HandResult(HandRank.TWO_PAIR, getTiebreakers(counts, sorted), sorted);
        }
        if (groups.get(0) == 2) {
            return new HandResult(HandRank.ONE_PAIR, getTiebreakers(counts, sorted), sorted);
        }
        List<Integer> tb = new ArrayList<>();
        for (Card c : sorted) tb.add(c.getRank().getValue());
        return new HandResult(HandRank.HIGH_CARD, tb, sorted);
    }

    private static boolean isFlush(List<Card> cards) {
        Card.Suit suit = cards.get(0).getSuit();
        return cards.stream().allMatch(c -> c.getSuit() == suit);
    }

    private static boolean isStraight(List<Card> cards) {
        List<Integer> vals = new ArrayList<>();
        for (Card c : cards) vals.add(c.getRank().getValue());
        Collections.sort(vals, Collections.reverseOrder());

        // Check wheel (A-2-3-4-5)
        if (vals.equals(Arrays.asList(14, 5, 4, 3, 2))) return true;

        for (int i = 0; i < vals.size() - 1; i++) {
            if (vals.get(i) - vals.get(i + 1) != 1) return false;
        }
        return true;
    }

    private static Map<Integer, Integer> getRankCounts(List<Card> cards) {
        Map<Integer, Integer> counts = new HashMap<>();
        for (Card c : cards) {
            counts.merge(c.getRank().getValue(), 1, Integer::sum);
        }
        return counts;
    }

    private static List<Integer> getGroupsSorted(Map<Integer, Integer> counts) {
        List<Integer> groups = new ArrayList<>(counts.values());
        groups.sort(Collections.reverseOrder());
        while (groups.size() < 5) groups.add(0);
        return groups;
    }

    private static List<Integer> getTiebreakers(Map<Integer, Integer> counts, List<Card> sorted) {
        // Sort by group size desc, then rank desc
        List<Map.Entry<Integer, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort((a, b) -> {
            int cmp = Integer.compare(b.getValue(), a.getValue());
            if (cmp != 0) return cmp;
            return Integer.compare(b.getKey(), a.getKey());
        });
        List<Integer> tb = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : entries) {
            for (int i = 0; i < e.getValue(); i++) tb.add(e.getKey());
        }
        return tb;
    }

    private static List<List<Card>> combinations(List<Card> cards, int k) {
        List<List<Card>> result = new ArrayList<>();
        combine(cards, k, 0, new ArrayList<>(), result);
        return result;
    }

    private static void combine(List<Card> cards, int k, int start,
                                 List<Card> current, List<List<Card>> result) {
        if (current.size() == k) {
            result.add(new ArrayList<>(current));
            return;
        }
        for (int i = start; i < cards.size(); i++) {
            current.add(cards.get(i));
            combine(cards, k, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }
}
