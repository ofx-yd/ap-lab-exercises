package com.poker.ui;

import com.poker.engine.GameEngine;
import com.poker.engine.HandEvaluator;
import com.poker.model.Card;
import com.poker.model.Player;
import com.poker.ui.components.CardView;
import com.poker.ui.components.PlayerSeatView;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Ellipse;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.*;

public class GameTable extends VBox {

    private final GameEngine engine;
    private final Map<Player, PlayerSeatView> seatViews = new LinkedHashMap<>();

    // Felt
    private final Ellipse feltEl = new Ellipse();
    private final Ellipse railEl = new Ellipse();
    private final HBox communityArea = new HBox(8);
    private final Label potLabel   = new Label("Pot: $0");
    private final Label stateLabel = new Label("");
    private final Label winnerLabel= new Label("");

    // Seats
    private final HBox topSeats = new HBox(10);
    private final HBox humanBox = new HBox();

    // Buttons
    private final Button foldBtn      = new Button("Fold");
    private final Button checkCallBtn = new Button("Check");
    private final Button raiseBtn     = new Button("Raise");
    private final Button allInBtn     = new Button("All In");
    private final Button newHandBtn   = new Button("▶ New Hand");
    private final Button helpBtn      = new Button("❓ Rules");
    private final Slider raiseSlider  = new Slider();
    private final Label  raiseLabel   = new Label("$40");

    private final TextArea gameLog = new TextArea();

    public GameTable(GameEngine engine) {
        this.engine = engine;
        setStyle("-fx-background-color:#080e1a;");
        setFillWidth(true);

        // ── Row 1: AI seats (top) ──────────────────────────────────────────
        topSeats.setAlignment(Pos.CENTER);
        topSeats.setPadding(new Insets(8,8,4,8));
        topSeats.setStyle("-fx-background-color:transparent;");

        // ── Row 2: Center (felt + log side by side) ────────────────────────
        StackPane feltStack = buildFelt();
        VBox logBox = buildLog();
        HBox centerRow = new HBox(feltStack, logBox);
        HBox.setHgrow(feltStack, Priority.ALWAYS);
        HBox.setHgrow(logBox, Priority.NEVER);
        centerRow.setAlignment(Pos.CENTER);
        VBox.setVgrow(centerRow, Priority.ALWAYS);

        // ── Row 3: Bottom controls ─────────────────────────────────────────
        HBox bottomRow = buildBottom();

        getChildren().addAll(topSeats, centerRow, bottomRow);

        wireButtons();
        engine.addListener(makeListener());
    }

    // ── Felt ──────────────────────────────────────────────────────────────
    private StackPane buildFelt() {
        railEl.setFill(Color.TRANSPARENT);
        railEl.setStroke(Color.rgb(90,55,20));
        railEl.setStrokeWidth(12);

        feltEl.setFill(new LinearGradient(0,0,1,1,true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(22,105,45)),
                new Stop(.5,Color.rgb(32,135,58)),
                new Stop(1, Color.rgb(16,82,33))));
        feltEl.setEffect(new DropShadow(20, Color.rgb(0,0,0,.7)));

        potLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        potLabel.setTextFill(Color.rgb(255,215,0));
        stateLabel.setFont(Font.font("Georgia", 13));
        stateLabel.setTextFill(Color.rgb(190,220,190));
        winnerLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        winnerLabel.setTextFill(Color.rgb(255,215,0));
        winnerLabel.setWrapText(true);
        winnerLabel.setTextAlignment(TextAlignment.CENTER);
        communityArea.setAlignment(Pos.CENTER);

        VBox info = new VBox(6, potLabel, communityArea, stateLabel, winnerLabel);
        info.setAlignment(Pos.CENTER);
        info.setMouseTransparent(true);

        StackPane stack = new StackPane(railEl, feltEl, info);
        stack.setAlignment(Pos.CENTER);
        stack.setMinSize(300, 180);

        // Resize ellipses when stack resizes
        stack.widthProperty().addListener((o,ov,nv) -> {
            double rx = nv.doubleValue() * 0.43;
            feltEl.setRadiusX(rx); railEl.setRadiusX(rx+12);
            winnerLabel.setMaxWidth(rx*1.6);
        });
        stack.heightProperty().addListener((o,ov,nv) -> {
            double ry = nv.doubleValue() * 0.42;
            feltEl.setRadiusY(ry); railEl.setRadiusY(ry+12);
        });
        return stack;
    }

    // ── Log ───────────────────────────────────────────────────────────────
    private VBox buildLog() {
        gameLog.setEditable(false);
        gameLog.setWrapText(true);
        gameLog.setStyle("-fx-control-inner-background:#0a1018;-fx-text-fill:#88bb88;" +
                "-fx-font-family:'Courier New';-fx-font-size:11;");
        VBox.setVgrow(gameLog, Priority.ALWAYS);

        Label t = new Label("Game Log");
        t.setFont(Font.font("Georgia", FontWeight.BOLD, 12));
        t.setTextFill(Color.rgb(140,190,140));

        VBox box = new VBox(4, t, gameLog);
        box.setPrefWidth(200);
        box.setMinWidth(150);
        box.setMaxWidth(220);
        box.setPadding(new Insets(8,6,8,6));
        box.setStyle("-fx-background-color:#0a1018;-fx-border-color:#1a3a2a;-fx-border-width:0 0 0 1;");
        VBox.setVgrow(box, Priority.ALWAYS);
        return box;
    }

    // ── Bottom ────────────────────────────────────────────────────────────
    private HBox buildBottom() {
        // Human seat on left
        humanBox.setAlignment(Pos.CENTER_LEFT);
        humanBox.setPadding(new Insets(4,8,4,8));

        // Controls on right
        styleBtn(foldBtn,      "#6a1010","#b01818");
        styleBtn(checkCallBtn, "#105010","#187018");
        styleBtn(raiseBtn,     "#101850","#1830a0");
        styleBtn(allInBtn,     "#501050","#901890");
        styleBtn(newHandBtn,   "#3a2000","#b06000");
        styleBtn(helpBtn,      "#102030","#204060");
        newHandBtn.setVisible(false);

        raiseSlider.setMin(20); raiseSlider.setMax(1000); raiseSlider.setValue(40);
        raiseSlider.setPrefWidth(160);
        raiseSlider.setStyle("-fx-control-inner-background:#1a3a5c;");
        raiseSlider.valueProperty().addListener((o,ov,nv)->raiseLabel.setText("$"+nv.intValue()));
        raiseLabel.setTextFill(Color.rgb(255,215,0));
        raiseLabel.setFont(Font.font("Courier New", FontWeight.BOLD, 12));
        Label rTxt = new Label("Raise:");
        rTxt.setTextFill(Color.rgb(180,180,180));
        rTxt.setFont(Font.font("Georgia",11));

        HBox raiseRow = new HBox(6, rTxt, raiseSlider, raiseLabel);
        raiseRow.setAlignment(Pos.CENTER);

        HBox btnRow = new HBox(8, foldBtn, checkCallBtn, raiseBtn, allInBtn);
        btnRow.setAlignment(Pos.CENTER);

        HBox extraRow = new HBox(8, newHandBtn, helpBtn);
        extraRow.setAlignment(Pos.CENTER);

        VBox controlBox = new VBox(6, raiseRow, btnRow, extraRow);
        controlBox.setAlignment(Pos.CENTER);
        controlBox.setPadding(new Insets(8,10,10,10));

        HBox row = new HBox(humanBox, controlBox);
        HBox.setHgrow(controlBox, Priority.ALWAYS);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color:#080e18;-fx-border-color:#1a3020;-fx-border-width:2 0 0 0;");
        row.setMinHeight(190);
        row.setMaxHeight(210);
        return row;
    }

    // ── Seats ─────────────────────────────────────────────────────────────
    public void initializeSeats() {
        seatViews.clear();
        topSeats.getChildren().clear();
        humanBox.getChildren().clear();

        for (Player p : engine.getPlayers().stream().filter(x->!x.isHuman()).toList()) {
            PlayerSeatView sv = new PlayerSeatView(p);
            seatViews.put(p, sv);
            topSeats.getChildren().add(sv);
        }
        Player h = engine.getHumanPlayer();
        if (h != null) {
            PlayerSeatView sv = new PlayerSeatView(h);
            seatViews.put(h, sv);
            humanBox.getChildren().add(sv);
        }
    }

    // ── Wire ─────────────────────────────────────────────────────────────
    private void wireButtons() {
        setActionEnabled(false);
        foldBtn.setOnAction(e->{setActionEnabled(false);engine.playerAction(GameEngine.BettingAction.FOLD,0);});
        checkCallBtn.setOnAction(e->{
            setActionEnabled(false);
            Player h=engine.getHumanPlayer();
            int tc=engine.getCurrentBet()-(h!=null?h.getCurrentBet():0);
            engine.playerAction(tc<=0?GameEngine.BettingAction.CHECK:GameEngine.BettingAction.CALL,0);
        });
        raiseBtn.setOnAction(e->{setActionEnabled(false);engine.playerAction(GameEngine.BettingAction.RAISE,(int)raiseSlider.getValue());});
        allInBtn.setOnAction(e->{setActionEnabled(false);engine.playerAction(GameEngine.BettingAction.ALL_IN,0);});
        newHandBtn.setOnAction(e->{
            newHandBtn.setVisible(false);
            winnerLabel.setText(""); winnerLabel.setEffect(null); stateLabel.setText("");
            communityArea.getChildren().clear();
            seatViews.values().forEach(PlayerSeatView::clearCards);
            engine.startNewHand();
        });
        helpBtn.setOnAction(e->{
            Stage stage=(Stage)helpBtn.getScene().getWindow();
            HelpDialog.show(stage);
        });
    }

    // ── Listener ─────────────────────────────────────────────────────────
    private GameEngine.GameEventListener makeListener() {
        return new GameEngine.GameEventListener() {
            @Override public void onGameStateChanged(GameEngine.GameState s) {
                Platform.runLater(()->{
                    switch(s){
                        case PRE_FLOP ->{stateLabel.setText("Pre-Flop");winnerLabel.setText("");winnerLabel.setEffect(null);refresh();updateDealerChip();seatViews.values().forEach(PlayerSeatView::updateCards);}
                        case FLOP    -> stateLabel.setText("The Flop");
                        case TURN    -> stateLabel.setText("The Turn");
                        case RIVER   -> stateLabel.setText("The River");
                        case SHOWDOWN->{stateLabel.setText("Showdown!");seatViews.values().forEach(PlayerSeatView::revealCards);}
                        case HAND_OVER->{stateLabel.setText("Hand Over");newHandBtn.setVisible(true);setActionEnabled(false);refresh();}
                        default->{}
                    }
                });
            }
            @Override public void onPlayerAction(Player p,GameEngine.BettingAction a,int amt){
                Platform.runLater(()->{PlayerSeatView sv=seatViews.get(p);if(sv!=null){sv.refresh();sv.showActionPulse(al(a));}updateCC();});
            }
            @Override public void onPotUpdated(int pot){Platform.runLater(()->potLabel.setText("Pot: $"+pot));}
            @Override public void onCommunityCardsDealt(List<Card> cards){Platform.runLater(()->showCards(cards));}
            @Override public void onWinner(List<Player> w,int amt,HandEvaluator.HandResult r){Platform.runLater(()->showWinner(w,amt,r));}
            @Override public void onMessage(String msg){Platform.runLater(()->gameLog.appendText(msg+"\n"));}
            @Override public void onCurrentPlayerChanged(Player p){
                Platform.runLater(()->{
                    seatViews.values().forEach(sv->sv.setActive(false));
                    PlayerSeatView sv=seatViews.get(p);if(sv!=null)sv.setActive(true);
                    boolean my=p.isHuman()&&p.isActive();
                    setActionEnabled(my);
                    if(my){updateCC();updateSlider();}
                });
            }
        };
    }

    private void showCards(List<Card> cards){
        communityArea.getChildren().clear();
        for(int i=0;i<cards.size();i++){
            CardView cv=new CardView(cards.get(i));
            PauseTransition pt=new PauseTransition(Duration.millis(i*180));
            pt.setOnFinished(e->{communityArea.getChildren().add(cv);cv.animateDeal();});
            pt.play();
        }
    }
    private void showWinner(List<Player> w,int amt,HandEvaluator.HandResult r){
        String t=w.size()==1?"🏆 "+w.get(0).getName()+" wins $"+amt+(r!=null?"\n"+r.getDescription():"")
                :"Split pot! "+w.stream().map(Player::getName).reduce("",(a,b)->a+" "+b).trim();
        winnerLabel.setText(t);
        ScaleTransition s1=new ScaleTransition(Duration.millis(280),winnerLabel);
        s1.setFromX(.5);s1.setToX(1.1);s1.setFromY(.5);s1.setToY(1.1);
        ScaleTransition s2=new ScaleTransition(Duration.millis(140),winnerLabel);
        s2.setFromX(1.1);s2.setToX(1.);s2.setFromY(1.1);s2.setToY(1.);
        new SequentialTransition(s1,s2).play();
        winnerLabel.setEffect(new Glow(.6));
        refresh();
    }
    private void updateDealerChip() {
        List<Player> players = engine.getPlayers();
        int dealerIdx = engine.getDealerIndex();
        Player dealer = (dealerIdx >= 0 && dealerIdx < players.size()) ? players.get(dealerIdx) : null;
        seatViews.forEach((p, sv) -> sv.showDealerChip(p == dealer));
    }

    private void refresh(){seatViews.values().forEach(PlayerSeatView::refresh);}
    private void setActionEnabled(boolean on){
        for(Button b:List.of(foldBtn,checkCallBtn,raiseBtn,allInBtn)){b.setDisable(!on);b.setOpacity(on?1.:.4);}
        raiseSlider.setDisable(!on);
    }
    private void updateCC(){
        Player h=engine.getHumanPlayer();if(h==null)return;
        int tc=engine.getCurrentBet()-h.getCurrentBet();
        checkCallBtn.setText(tc<=0?"Check":"Call $"+tc);
    }
    private void updateSlider(){
        Player h=engine.getHumanPlayer();if(h==null)return;
        int bb=engine.getBigBlind(),max=h.getChips();
        raiseSlider.setMin(bb);raiseSlider.setMax(Math.max(max,bb));raiseSlider.setValue(Math.min(bb*2,max));
    }
    private String al(GameEngine.BettingAction a){
        return switch(a){case FOLD->"Fold";case CHECK->"Check";case CALL->"Call";case RAISE->"Raise";case ALL_IN->"ALL IN!";};
    }
    private void styleBtn(Button b,String n,String h){
        String t="-fx-background-color:%s;-fx-text-fill:white;-fx-font-size:12px;-fx-font-family:Georgia;-fx-font-weight:bold;-fx-padding:7 14;-fx-background-radius:6;-fx-cursor:hand;";
        b.setStyle(String.format(t,n));
        b.setOnMouseEntered(e->b.setStyle(String.format(t,h)));
        b.setOnMouseExited(e->b.setStyle(String.format(t,n)));
        b.setPrefWidth(100);
    }
}
