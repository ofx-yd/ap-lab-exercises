package com.poker.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Game manual and poker laws dialog.
 */
public class HelpDialog {

    public static void show(Stage owner) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(owner);
        dialog.initStyle(StageStyle.DECORATED);
        dialog.setTitle("Poker Manual & Laws");
        dialog.setResizable(true);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color:#0d1a2a;");

        tabs.getTabs().addAll(
            makeTab("How to Play",     howToPlay()),
            makeTab("Hand Rankings",   handRankings()),
            makeTab("Betting Rules",   bettingRules()),
            makeTab("Official Laws",   officialLaws()),
            makeTab("Strategy Tips",   strategyTips())
        );

        VBox root = new VBox(tabs);
        root.setStyle("-fx-background-color:#0d1a2a;");
        VBox.setVgrow(tabs, Priority.ALWAYS);

        Button close = new Button("Close");
        close.setStyle("-fx-background-color:#7a3000;-fx-text-fill:white;-fx-font-size:13px;" +
                "-fx-font-family:Georgia;-fx-font-weight:bold;-fx-padding:8 30;-fx-background-radius:7;-fx-cursor:hand;");
        close.setOnAction(e -> dialog.close());
        HBox btnBar = new HBox(close);
        btnBar.setAlignment(Pos.CENTER);
        btnBar.setPadding(new Insets(10));
        btnBar.setStyle("-fx-background-color:#0d1a2a;");
        root.getChildren().add(btnBar);

        Scene scene = new Scene(root, 720, 620);
        dialog.setScene(scene);
        dialog.show();
    }

    private static Tab makeTab(String title, ScrollPane content) {
        Tab tab = new Tab(title, content);
        tab.setStyle("-fx-background-color:#0d1a2a;-fx-text-fill:white;");
        return tab;
    }

    private static ScrollPane howToPlay() {
        return scroll(section("🎯 Objective",
            "Win chips by forming the best 5-card poker hand, or by making all other players fold.\n") +

            section("🃏 Game Flow",
            "1. BLINDS — The two players left of the dealer post forced bets:\n" +
            "   • Small Blind: $10   • Big Blind: $20\n\n" +
            "2. PRE-FLOP — Each player receives 2 private hole cards. Betting starts left of the big blind.\n\n" +
            "3. FLOP — 3 community cards are dealt face-up. Betting round.\n\n" +
            "4. TURN — 1 more community card. Betting round.\n\n" +
            "5. RIVER — Final community card. Last betting round.\n\n" +
            "6. SHOWDOWN — Remaining players reveal hands. Best hand wins the pot.\n") +

            section("🎮 Your Controls",
            "• FOLD     — Discard your hand, lose any bets made this hand.\n" +
            "• CHECK    — Pass action (only if no one has bet).\n" +
            "• CALL     — Match the current highest bet.\n" +
            "• RAISE    — Increase the bet using the slider.\n" +
            "• ALL IN   — Bet all your remaining chips.\n" +
            "• DEAL NEW HAND — Start the next hand after one ends.\n") +

            section("🤖 AI Opponents",
            "• Alex  — Conservative: folds weak hands, bets cautiously.\n" +
            "• Blake — Balanced: moderate aggression, adapts to the board.\n" +
            "• Casey — Aggressive: bluffs often, raises frequently.\n" +
            "• Dana  — Balanced (rotates personality each session).\n"));
    }

    private static ScrollPane handRankings() {
        return scroll(section("🏆 Hand Rankings (Best → Worst)",
            "Rank  Hand              Example\n" +
            "─────────────────────────────────────────────\n" +
            " 1.   Royal Flush      A♠ K♠ Q♠ J♠ 10♠\n" +
            "      Five highest cards of the same suit.\n\n" +
            " 2.   Straight Flush   7♥ 8♥ 9♥ 10♥ J♥\n" +
            "      Five consecutive cards, same suit.\n\n" +
            " 3.   Four of a Kind   K♠ K♥ K♦ K♣ 3♠\n" +
            "      Four cards of the same rank.\n\n" +
            " 4.   Full House       Q♠ Q♥ Q♦ 4♣ 4♥\n" +
            "      Three of a kind + a pair.\n\n" +
            " 5.   Flush            A♦ 9♦ 7♦ 4♦ 2♦\n" +
            "      Any five cards of the same suit.\n\n" +
            " 6.   Straight         5♣ 6♦ 7♥ 8♠ 9♣\n" +
            "      Five consecutive cards, any suits.\n\n" +
            " 7.   Three of a Kind  J♠ J♥ J♦ 8♣ 2♠\n" +
            "      Three cards of the same rank.\n\n" +
            " 8.   Two Pair         A♠ A♥ 9♦ 9♣ 3♠\n" +
            "      Two different pairs.\n\n" +
            " 9.   One Pair         10♠ 10♥ K♦ 5♣ 2♠\n" +
            "      Two cards of the same rank.\n\n" +
            "10.   High Card        A♠ J♦ 8♥ 4♣ 2♦\n" +
            "      No combination — highest card plays.\n\n") +

            section("🔍 Tiebreakers",
            "If two players have the same hand type:\n" +
            "• Compare the highest card in the hand.\n" +
            "• If still tied, compare the next highest card (kicker).\n" +
            "• Exact ties split the pot equally.\n" +
            "• Suits are NEVER used to break ties in Texas Hold'em.\n"));
    }

    private static ScrollPane bettingRules() {
        return scroll(section("💰 Betting Structure",
            "This game uses No-Limit Texas Hold'em:\n" +
            "• A player may bet ANY amount up to all their chips at any time.\n" +
            "• Minimum raise = the size of the previous raise (or Big Blind if first raise).\n" +
            "• Starting chips: $1,000 per player.\n" +
            "• Small Blind: $10   Big Blind: $20\n") +

            section("🔄 Betting Order",
            "Pre-Flop:\n" +
            "  Action starts left of the Big Blind and goes clockwise.\n\n" +
            "Flop, Turn, River:\n" +
            "  Action starts left of the Dealer and goes clockwise.\n") +

            section("⚡ All-In Rules",
            "• A player may go all-in at any time.\n" +
            "• If an all-in player cannot match a bet, a side pot is created.\n" +
            "• The all-in player can only win from the main pot (up to their contribution).\n" +
            "• Other active players compete for the side pot.\n") +

            section("✅ Checking",
            "• You may only check if no bet has been made this round.\n" +
            "• Checking passes action to the next player.\n" +
            "• If all players check, the next community card is dealt.\n") +

            section("🔁 Raising",
            "• A raise must be at least the size of the previous bet or raise.\n" +
            "• After a raise, all other players must call, re-raise, or fold.\n" +
            "• There is no cap on re-raises in No-Limit.\n"));
    }

    private static ScrollPane officialLaws() {
        return scroll(section("📜 Official Texas Hold'em Laws",
            "These rules follow the standard TDA (Tournament Directors Association) guidelines.\n") +

            section("Law 1 — The Deal",
            "• A standard 52-card deck is used, shuffled before each hand.\n" +
            "• Each player receives exactly 2 hole cards, dealt one at a time, clockwise.\n" +
            "• Cards must be dealt face-down and kept private until showdown.\n") +

            section("Law 2 — Blinds & Antes",
            "• The player immediately left of the Dealer posts the Small Blind.\n" +
            "• The next player posts the Big Blind (= 2× Small Blind).\n" +
            "• Blinds are live bets — the Big Blind may raise even if no one else raised.\n" +
            "• The Dealer button moves one seat clockwise after each hand.\n") +

            section("Law 3 — Community Cards",
            "• The Flop: 3 cards dealt after the first burn card.\n" +
            "• The Turn: 1 card dealt after the second burn card.\n" +
            "• The River: 1 card dealt after the third burn card.\n" +
            "• All 5 community cards are shared by all active players.\n") +

            section("Law 4 — Showdown",
            "• The last aggressor (raiser) must show first.\n" +
            "• Other players may show or muck (discard face-down).\n" +
            "• The best 5-card hand from any combination of hole + community wins.\n" +
            "• Cards speak: the best hand wins regardless of what the player declares.\n") +

            section("Law 5 — Misdeals",
            "• If a card is exposed during the deal, a misdeal may be declared.\n" +
            "• Misdeals result in a re-deal with the same dealer.\n" +
            "• Once all players have seen their cards and action begins, the deal stands.\n") +

            section("Law 6 — Dead Hands",
            "• A player's hand is dead if they act out of turn with a clear intent.\n" +
            "• Folding out of turn does not void the hand but is binding.\n" +
            "• Verbal declarations of bet/raise/fold are binding in most cardrooms.\n") +

            section("Law 7 — Etiquette",
            "• Act in turn — do not act before it is your turn.\n" +
            "• Do not discuss your hand during play.\n" +
            "• Do not advise another player on how to play their hand.\n" +
            "• Respect the dealer and other players at all times.\n"));
    }

    private static ScrollPane strategyTips() {
        return scroll(section("🧠 Beginner Strategy",
            "• Play tight pre-flop — only play strong starting hands.\n" +
            "• Position matters — acting last (close to dealer) gives a major advantage.\n" +
            "• Don't chase draws unless the pot odds justify it.\n" +
            "• Fold when you're beaten — saving chips is winning chips.\n") +

            section("📊 Starting Hand Guide",
            "STRONG (always play):   AA, KK, QQ, JJ, AK\n" +
            "GOOD   (usually play):  TT, 99, AQ, AJ, KQ\n" +
            "PLAYABLE (with position): 88–22, suited connectors (e.g. 8♠9♠)\n" +
            "WEAK   (usually fold):  Low offsuit cards, random low pairs\n") +

            section("💡 Pot Odds",
            "Pot odds = pot size ÷ call amount.\n" +
            "Example: Pot = $100, Call = $20 → odds = 5:1.\n" +
            "If your chance of winning is > 1 in 6 (~17%), calling is profitable.\n") +

            section("🎭 Bluffing",
            "• Bluff selectively — against 1-2 opponents, not 5.\n" +
            "• A semi-bluff (drawing hand) is safer than a pure bluff.\n" +
            "• Represent a believable hand — your betting should tell a story.\n" +
            "• Don't bluff calling stations (players who call everything).\n") +

            section("📈 Bankroll Management",
            "• Never risk more than 5% of your total bankroll in one session.\n" +
            "• Move down in stakes if you lose 20% of your bankroll.\n" +
            "• Variance is normal — short-term results don't reflect skill.\n" +
            "• Track your results to identify leaks in your game.\n"));
    }

    private static String section(String title, String body) {
        return "━━━ " + title + " ━━━\n" + body + "\n";
    }

    private static ScrollPane scroll(String text) {
        TextArea area = new TextArea(text);
        area.setEditable(false);
        area.setWrapText(true);
        area.setStyle(
            "-fx-control-inner-background:#0d1a2a;" +
            "-fx-text-fill:#c8e8c8;" +
            "-fx-font-family:'Courier New';-fx-font-size:12;" +
            "-fx-border-color:transparent;"
        );

        ScrollPane sp = new ScrollPane(area);
        sp.setFitToWidth(true);
        sp.setFitToHeight(true);
        sp.setStyle("-fx-background-color:#0d1a2a;-fx-border-color:transparent;");
        return sp;
    }
}
