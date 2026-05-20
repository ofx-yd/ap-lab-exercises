package com.poker.engine;

import com.poker.model.*;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.util.Duration;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Consumer;

/**
 * Core Texas Hold'em game engine.
 * AI actions are delayed via JavaFX PauseTransition so the human player
 * always has a chance to see the UI and act.
 */
public class GameEngine {

    public enum GameState {
        WAITING, PRE_FLOP, FLOP, TURN, RIVER, SHOWDOWN, HAND_OVER
    }

    public enum BettingAction {
        FOLD, CHECK, CALL, RAISE, ALL_IN
    }

    public interface GameEventListener {
        void onGameStateChanged(GameState newState);
        void onPlayerAction(Player player, BettingAction action, int amount);
        void onPotUpdated(int pot);
        void onCommunityCardsDealt(List<Card> cards);
        void onWinner(List<Player> winners, int amount, HandEvaluator.HandResult handResult);
        void onMessage(String message);
        void onCurrentPlayerChanged(Player player);
    }

    private static final int STARTING_CHIPS = 1000;
    private static final int SMALL_BLIND = 10;
    private static final int BIG_BLIND = 20;
    private static final double AI_DELAY_SECONDS = 1.2;

    private final List<Player> players = new ArrayList<>();
    private final Deck deck = new Deck();
    private final List<Card> communityCards = new ArrayList<>();
    private final List<GameEventListener> listeners = new ArrayList<>();
    private final Map<Player, AIEngine> aiEngines = new HashMap<>();

    private GameState gameState = GameState.WAITING;
    private int pot;
    private int currentBet;
    private int dealerIndex = 0;
    private int currentPlayerIndex;
    private boolean waitingForHuman = false;

    public void addListener(GameEventListener l) { listeners.add(l); }

    // ── Setup ──────────────────────────────────────────────────────────────
    public void setupGame(int numAI) {
        players.clear();
        aiEngines.clear();
        players.add(new Player("You", Player.PlayerType.HUMAN, STARTING_CHIPS, 0));
        String[] names = {"Alex", "Blake", "Casey", "Dana", "Ellis"};
        AIEngine.AIPersonality[] pers = AIEngine.AIPersonality.values();
        for (int i = 0; i < Math.min(numAI, 5); i++) {
            Player ai = new Player(names[i], Player.PlayerType.AI, STARTING_CHIPS, i + 1);
            players.add(ai);
            aiEngines.put(ai, new AIEngine(pers[i % pers.length]));
        }
    }

    // ── New hand ───────────────────────────────────────────────────────────
    public void startNewHand() {
        communityCards.clear();
        pot = 0;
        currentBet = 0;
        waitingForHuman = false;
        actedThisStreet.clear();

        players.forEach(p -> {
            if (p.getChips() <= 0) p.setStatus(Player.PlayerStatus.ELIMINATED);
            else p.resetForNewHand();
        });

        List<Player> active = activePlayers();
        if (active.size() < 2) { emit(l -> l.onMessage("Game over!")); return; }

        // Advance dealer
        do { dealerIndex = (dealerIndex + 1) % players.size(); }
        while (players.get(dealerIndex).isEliminated());

        deck.reset();
        for (Player p : active) { p.addHoleCard(deck.deal()); p.addHoleCard(deck.deal()); }

        int sbIdx = nextActive(dealerIndex);
        int bbIdx = nextActive(sbIdx);
        postBlind(players.get(sbIdx), SMALL_BLIND, "posts small blind");
        postBlind(players.get(bbIdx), BIG_BLIND,   "posts big blind");
        currentBet = BIG_BLIND;
        currentPlayerIndex = nextActive(bbIdx);

        gameState = GameState.PRE_FLOP;
        emit(l -> l.onGameStateChanged(gameState));
        emit(l -> l.onPotUpdated(pot));
        emit(l -> l.onMessage("New hand — Dealer: " + players.get(dealerIndex).getName()));
        processTurn();
    }

    private void postBlind(Player p, int amount, String label) {
        int paid = p.placeBet(Math.min(amount, p.getChips()));
        pot += paid;
        emit(l -> l.onMessage(p.getName() + " " + label + " ($" + paid + ")"));
    }

    // ── Turn processing ────────────────────────────────────────────────────
    private void processTurn() {
        // Skip folded/eliminated/all-in players
        int start = currentPlayerIndex;
        while (!canAct(players.get(currentPlayerIndex))) {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            if (currentPlayerIndex == start) { advanceStreet(); return; }
        }

        Player cur = players.get(currentPlayerIndex);
        emit(l -> l.onCurrentPlayerChanged(cur));

        if (cur.isHuman()) {
            waitingForHuman = true;
            // UI is now waiting — buttons will be enabled by onCurrentPlayerChanged
        } else {
            waitingForHuman = false;
            emit(l -> l.onMessage(cur.getName() + " is thinking..."));
            // Delay AI action so player can see what's happening
            PauseTransition pause = new PauseTransition(Duration.seconds(AI_DELAY_SECONDS));
            pause.setOnFinished(e -> Platform.runLater(() -> {
                if (gameState != GameState.HAND_OVER && gameState != GameState.WAITING) {
                    performAIAction(cur);
                }
            }));
            pause.play();
        }
    }

    private boolean canAct(Player p) {
        return p.isActive(); // ACTIVE only — folded and all-in cannot act
    }

    // ── Human action (called from UI) ──────────────────────────────────────
    public void playerAction(BettingAction action, int raiseAmount) {
        if (!waitingForHuman) return;
        Player human = players.get(currentPlayerIndex);
        if (!human.isHuman() || !human.isActive()) return;
        waitingForHuman = false;
        executeAction(human, action, raiseAmount);
    }

    // ── AI action ──────────────────────────────────────────────────────────
    private void performAIAction(Player ai) {
        AIEngine engine = aiEngines.get(ai);
        if (engine == null || !ai.isActive()) { advanceToNext(); return; }
        AIEngine.Decision d = engine.decide(ai, communityCards, currentBet,
                ai.getCurrentBet(), pot, BIG_BLIND);
        BettingAction action = switch (d.action) {
            case FOLD   -> BettingAction.FOLD;
            case CHECK  -> BettingAction.CHECK;
            case CALL   -> BettingAction.CALL;
            case RAISE  -> BettingAction.RAISE;
            case ALL_IN -> BettingAction.ALL_IN;
        };
        executeAction(ai, action, d.amount);
    }

    // ── Execute any action ─────────────────────────────────────────────────
    private void executeAction(Player player, BettingAction action, int raiseAmount) {
        int toCall = currentBet - player.getCurrentBet();

        switch (action) {
            case FOLD -> {
                player.fold();
                emit(l -> l.onPlayerAction(player, action, 0));
                emit(l -> l.onMessage(player.getName() + " folds"));
            }
            case CHECK -> {
                if (toCall > 0) { // can't check, treat as call
                    int paid = player.placeBet(toCall);
                    pot += paid;
                    emit(l -> l.onPlayerAction(player, BettingAction.CALL, paid));
                    emit(l -> l.onPotUpdated(pot));
                    emit(l -> l.onMessage(player.getName() + " calls $" + paid));
                } else {
                    player.check();
                    emit(l -> l.onPlayerAction(player, action, 0));
                    emit(l -> l.onMessage(player.getName() + " checks"));
                }
            }
            case CALL -> {
                if (toCall <= 0) {
                    player.check();
                    emit(l -> l.onPlayerAction(player, BettingAction.CHECK, 0));
                    emit(l -> l.onMessage(player.getName() + " checks"));
                } else {
                    int paid = player.placeBet(Math.min(toCall, player.getChips()));
                    pot += paid;
                    emit(l -> l.onPlayerAction(player, action, paid));
                    emit(l -> l.onPotUpdated(pot));
                    emit(l -> l.onMessage(player.getName() + (player.isAllIn() ? " calls all-in $" : " calls $") + paid));
                }
            }
            case RAISE -> {
                int totalBet = currentBet + Math.max(raiseAmount, BIG_BLIND);
                int paid = player.placeBet(Math.min(totalBet - player.getCurrentBet(), player.getChips()));
                pot += paid;
                currentBet = player.getCurrentBet();
                emit(l -> l.onPlayerAction(player, action, paid));
                emit(l -> l.onPotUpdated(pot));
                emit(l -> l.onMessage(player.getName() + " raises to $" + currentBet));
            }
            case ALL_IN -> {
                int paid = player.placeBet(player.getChips());
                pot += paid;
                if (player.getCurrentBet() > currentBet) currentBet = player.getCurrentBet();
                emit(l -> l.onPlayerAction(player, action, paid));
                emit(l -> l.onPotUpdated(pot));
                emit(l -> l.onMessage(player.getName() + " goes ALL IN ($" + paid + ")"));
            }
        }

        advanceToNext();
    }

    // Tracks which players have acted this street
    private final Set<Player> actedThisStreet = new HashSet<>();

    private void advanceToNext() {
        // Mark current player as having acted
        actedThisStreet.add(players.get(currentPlayerIndex));

        List<Player> notFolded = players.stream()
                .filter(p -> !p.isFolded() && !p.isEliminated()).toList();

        // Only one player remains
        if (notFolded.size() == 1) { awardPot(notFolded); return; }

        List<Player> canAct = notFolded.stream().filter(p -> !p.isAllIn()).toList();

        // Street is over when all who can act have acted AND all bets are equal
        boolean allActed   = actedThisStreet.containsAll(canAct);
        boolean allMatched = canAct.stream().allMatch(p -> p.getCurrentBet() == currentBet);

        if (canAct.isEmpty() || (allActed && allMatched)) {
            advanceStreet();
        } else {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            processTurn();
        }
    }

    // ── Street progression ─────────────────────────────────────────────────
    private void advanceStreet() {
        players.forEach(Player::resetBetForStreet);
        currentBet = 0;
        actedThisStreet.clear();

        switch (gameState) {
            case PRE_FLOP -> dealFlop();
            case FLOP     -> dealTurn();
            case TURN     -> dealRiver();
            case RIVER    -> showdown();
            default -> {}
        }
    }

    private void dealFlop() {
        deck.deal();
        communityCards.add(deck.deal()); communityCards.add(deck.deal()); communityCards.add(deck.deal());
        gameState = GameState.FLOP;
        emit(l -> l.onGameStateChanged(gameState));
        emit(l -> l.onCommunityCardsDealt(new ArrayList<>(communityCards)));
        emit(l -> l.onMessage("─── Flop ───"));
        startStreet();
    }

    private void dealTurn() {
        deck.deal(); communityCards.add(deck.deal());
        gameState = GameState.TURN;
        emit(l -> l.onGameStateChanged(gameState));
        emit(l -> l.onCommunityCardsDealt(new ArrayList<>(communityCards)));
        emit(l -> l.onMessage("─── Turn ───"));
        startStreet();
    }

    private void dealRiver() {
        deck.deal(); communityCards.add(deck.deal());
        gameState = GameState.RIVER;
        emit(l -> l.onGameStateChanged(gameState));
        emit(l -> l.onCommunityCardsDealt(new ArrayList<>(communityCards)));
        emit(l -> l.onMessage("─── River ───"));
        startStreet();
    }

    private void startStreet() {
        currentPlayerIndex = nextActive(dealerIndex);
        processTurn();
    }

    private void showdown() {
        gameState = GameState.SHOWDOWN;
        emit(l -> l.onGameStateChanged(gameState));
        emit(l -> l.onMessage("─── Showdown ───"));

        List<Player> contenders = activePlayers().stream().filter(p -> !p.isFolded()).toList();
        Map<Player, HandEvaluator.HandResult> results = new LinkedHashMap<>();
        for (Player p : contenders) {
            List<Card> all = new ArrayList<>(p.getHoleCards());
            all.addAll(communityCards);
            HandEvaluator.HandResult r = HandEvaluator.evaluate(all);
            results.put(p, r);
            emit(l -> l.onMessage(p.getName() + ": " + r.getDescription()));
        }

        HandEvaluator.HandResult best = results.values().stream()
                .max(Comparator.naturalOrder()).orElse(null);
        List<Player> winners = results.entrySet().stream()
                .filter(e -> e.getValue().compareTo(best) == 0)
                .map(Map.Entry::getKey).toList();

        awardPot(winners);
    }

    private void awardPot(List<Player> winners) {
        int share = pot / winners.size();
        winners.forEach(w -> w.collectWinnings(share));
        HandEvaluator.HandResult result = (winners.size() == 1 && !communityCards.isEmpty())
                ? HandEvaluator.evaluate(allCards(winners.get(0))) : null;
        final int total = pot;
        emit(l -> l.onWinner(winners, total, result));
        winners.forEach(w -> emit(l -> l.onMessage(
                w.getName() + " wins $" + share + (result != null ? " — " + result.getDescription() : ""))));
        pot = 0;
        gameState = GameState.HAND_OVER;
        emit(l -> l.onGameStateChanged(gameState));
    }

    // ── Helpers ────────────────────────────────────────────────────────────
    private List<Player> activePlayers() {
        return players.stream()
                .filter(p -> p.isActive() || p.isAllIn())
                .filter(p -> !p.isEliminated())
                .toList();
    }

    private int nextActive(int from) {
        int idx = (from + 1) % players.size();
        int tries = 0;
        while ((players.get(idx).isFolded() || players.get(idx).isEliminated()
                || players.get(idx).isAllIn()) && tries < players.size()) {
            idx = (idx + 1) % players.size();
            tries++;
        }
        return idx;
    }

    private List<Card> allCards(Player p) {
        List<Card> all = new ArrayList<>(p.getHoleCards());
        all.addAll(communityCards);
        return all;
    }

    private void emit(Consumer<GameEventListener> action) {
        listeners.forEach(action);
    }

    // ── Getters ────────────────────────────────────────────────────────────
    public List<Player> getPlayers()          { return players; }
    public List<Card> getCommunityCards()     { return communityCards; }
    public int getPot()                       { return pot; }
    public int getCurrentBet()               { return currentBet; }
    public GameState getGameState()          { return gameState; }
    public int getSmallBlind()               { return SMALL_BLIND; }
    public int getBigBlind()                 { return BIG_BLIND; }
    public boolean isWaitingForHuman()       { return waitingForHuman; }
    public int getDealerIndex()             { return dealerIndex; }
    public Player getHumanPlayer() {
        return players.stream().filter(Player::isHuman).findFirst().orElse(null);
    }
}
