package com.poker.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A standard 52-card deck with shuffle and deal operations.
 */
public class Deck {

    private final List<Card> cards;
    private int dealIndex;

    public Deck() {
        cards = new ArrayList<>(52);
        dealIndex = 0;
        build();
    }

    private void build() {
        cards.clear();
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }
    }

    public void shuffle() {
        Collections.shuffle(cards);
        dealIndex = 0;
    }

    public Card deal() {
        if (dealIndex >= cards.size()) {
            throw new IllegalStateException("Deck is empty!");
        }
        return cards.get(dealIndex++);
    }

    public int remaining() {
        return cards.size() - dealIndex;
    }

    public void reset() {
        build();
        shuffle();
    }
}
