package com.poker.model;

/**
 * Represents a single playing card with a suit and rank.
 */
public class Card {

    public enum Suit {
        HEARTS("♥", "Hearts"),
        DIAMONDS("♦", "Diamonds"),
        CLUBS("♣", "Clubs"),
        SPADES("♠", "Spades");

        private final String symbol;
        private final String name;

        Suit(String symbol, String name) {
            this.symbol = symbol;
            this.name = name;
        }

        public String getSymbol() { return symbol; }
        public String getName() { return name; }

        public boolean isRed() {
            return this == HEARTS || this == DIAMONDS;
        }
    }

    public enum Rank {
        TWO(2, "2"), THREE(3, "3"), FOUR(4, "4"), FIVE(5, "5"),
        SIX(6, "6"), SEVEN(7, "7"), EIGHT(8, "8"), NINE(9, "9"),
        TEN(10, "10"), JACK(11, "J"), QUEEN(12, "Q"), KING(13, "K"), ACE(14, "A");

        private final int value;
        private final String display;

        Rank(int value, String display) {
            this.value = value;
            this.display = display;
        }

        public int getValue() { return value; }
        public String getDisplay() { return display; }
    }

    private final Suit suit;
    private final Rank rank;
    private boolean faceDown;

    public Card(Suit suit, Rank rank) {
        this.suit = suit;
        this.rank = rank;
        this.faceDown = false;
    }

    public Suit getSuit() { return suit; }
    public Rank getRank() { return rank; }
    public boolean isFaceDown() { return faceDown; }
    public void setFaceDown(boolean faceDown) { this.faceDown = faceDown; }

    @Override
    public String toString() {
        return rank.getDisplay() + suit.getSymbol();
    }
}
