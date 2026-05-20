package com.poker.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a poker player (human or AI) with chips, hole cards, and game state.
 */
public class Player {

    public enum PlayerType {
        HUMAN, AI
    }

    public enum PlayerStatus {
        ACTIVE, FOLDED, ALL_IN, ELIMINATED
    }

    private final String name;
    private final PlayerType type;
    private final int seatIndex;

    private int chips;
    private int currentBet;
    private int totalBetThisRound;
    private final List<Card> holeCards;
    private PlayerStatus status;
    private String lastAction;

    public Player(String name, PlayerType type, int startingChips, int seatIndex) {
        this.name = name;
        this.type = type;
        this.chips = startingChips;
        this.seatIndex = seatIndex;
        this.holeCards = new ArrayList<>(2);
        this.status = PlayerStatus.ACTIVE;
        this.currentBet = 0;
        this.totalBetThisRound = 0;
        this.lastAction = "";
    }

    // --- Card Management ---
    public void addHoleCard(Card card) {
        holeCards.add(card);
    }

    public void clearHoleCards() {
        holeCards.clear();
    }

    public List<Card> getHoleCards() {
        return holeCards;
    }

    // --- Betting ---
    public int placeBet(int amount) {
        int actual = Math.min(amount, chips);
        chips -= actual;
        currentBet += actual;
        totalBetThisRound += actual;
        if (chips == 0) status = PlayerStatus.ALL_IN;
        return actual;
    }

    public void resetBetForRound() {
        currentBet = 0;
        totalBetThisRound = 0;
    }

    public void resetBetForStreet() {
        currentBet = 0;
    }

    public void collectWinnings(int amount) {
        chips += amount;
    }

    public void fold() {
        status = PlayerStatus.FOLDED;
        lastAction = "Fold";
    }

    public void check() {
        lastAction = "Check";
    }

    public void resetForNewHand() {
        clearHoleCards();
        currentBet = 0;
        totalBetThisRound = 0;
        lastAction = "";
        if (status != PlayerStatus.ELIMINATED) {
            status = chips > 0 ? PlayerStatus.ACTIVE : PlayerStatus.ELIMINATED;
        }
    }

    // --- Getters / Setters ---
    public String getName() { return name; }
    public PlayerType getType() { return type; }
    public int getSeatIndex() { return seatIndex; }
    public int getChips() { return chips; }
    public int getCurrentBet() { return currentBet; }
    public int getTotalBetThisRound() { return totalBetThisRound; }
    public PlayerStatus getStatus() { return status; }
    public void setStatus(PlayerStatus status) { this.status = status; }
    public String getLastAction() { return lastAction; }
    public void setLastAction(String action) { this.lastAction = action; }

    public boolean isActive() { return status == PlayerStatus.ACTIVE; }
    public boolean isFolded() { return status == PlayerStatus.FOLDED; }
    public boolean isAllIn() { return status == PlayerStatus.ALL_IN; }
    public boolean isEliminated() { return status == PlayerStatus.ELIMINATED; }
    public boolean isHuman() { return type == PlayerType.HUMAN; }

    @Override
    public String toString() {
        return name + " ($" + chips + ")";
    }
}
