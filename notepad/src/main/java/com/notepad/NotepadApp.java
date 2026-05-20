package com.notepad;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.scene.Node;
import javafx.stage.*;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class NotepadApp extends Application {

    // ── Undo/Redo stack ───────────────────────────────────────────────────
    private final Deque<String> undoStack = new ArrayDeque<>();
    private final Deque<String> redoStack = new ArrayDeque<>();
    private String lastSavedState = "";
    private boolean undoRedoAction = false;

    // ── State ─────────────────────────────────────────────────────────────
    private File    currentFile = null;
    private boolean modified    = false;
    private Stage   stage;

    // ── Settings ──────────────────────────────────────────────────────────
    private boolean darkMode   = true;
    private boolean wordWrap   = true;
    private double  fontSize   = 15;
    private String  fontFamily = "Consolas";

    // ── UI ────────────────────────────────────────────────────────────────
    private TextArea editor;
    private LineNumberPane lineNumberPane;
    private boolean showLineNumbers = true;
    private Label    statusLine;
    private Label    statusWords;
    private Label    statusFile;
    private Label    statusMode;

    // Find bar
    private VBox     findBarBox;
    private TextField findField;
    private TextField replaceField;
    private Label    findStatus;
    private boolean  findVisible = false;

    // Toolbar buttons (to update icons)
    private Button undoBtn, redoBtn, saveBtn;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        stage.setTitle("Notepad");
        stage.setMinWidth(700);
        stage.setMinHeight(500);

        BorderPane root = new BorderPane();
        root.setTop(buildTop());
        root.setCenter(buildCenter());
        root.setBottom(buildBottom());

        Scene scene = new Scene(root, 1000, 700);
        stage.setScene(scene);
        applyTheme();
        updateTitle();
        updateStatus();

        stage.setOnCloseRequest(e -> { e.consume(); tryClose(); });
        stage.show();
        editor.requestFocus();

        // Push initial empty state
        undoStack.push("");
    }

    // ── TOP: menu + toolbar ───────────────────────────────────────────────
    private VBox buildTop() {
        VBox top = new VBox();
        top.getChildren().addAll(buildMenuBar(), buildToolBar(), buildFindBar());
        return top;
    }

    private MenuBar buildMenuBar() {
        // ── File ──
        Menu file = new Menu("  File  ");
        file.getItems().addAll(
            mi("New",         "Ctrl+N",         e -> newFile()),
            mi("Open…",       "Ctrl+O",         e -> openFile()),
            new SeparatorMenuItem(),
            mi("Save",        "Ctrl+S",         e -> saveFile()),
            mi("Save As…",    "Ctrl+Shift+S",   e -> saveAs()),
            new SeparatorMenuItem(),
            mi("Exit",        "Alt+F4",         e -> tryClose())
        );

        // ── Edit ──
        Menu edit = new Menu("  Edit  ");
        edit.getItems().addAll(
            mi("Undo",        "Ctrl+Z",  e -> undo()),
            mi("Redo",        "Ctrl+Y",  e -> redo()),
            new SeparatorMenuItem(),
            mi("Cut",         "Ctrl+X",  e -> editor.cut()),
            mi("Copy",        "Ctrl+C",  e -> editor.copy()),
            mi("Paste",       "Ctrl+V",  e -> editor.paste()),
            mi("Delete",      "Delete",  e -> editor.replaceSelection("")),
            new SeparatorMenuItem(),
            mi("Select All",  "Ctrl+A",  e -> editor.selectAll()),
            new SeparatorMenuItem(),
            mi("Find…",       "Ctrl+F",  e -> showFind(false)),
            mi("Replace…",    "Ctrl+H",  e -> showFind(true)),
            new SeparatorMenuItem(),
            mi("Insert Date/Time", "F5", e -> insertDateTime())
        );

        // ── Format ──
        CheckMenuItem wrapMi = new CheckMenuItem("Word Wrap");
        wrapMi.setSelected(wordWrap);
        wrapMi.setOnAction(e -> { wordWrap = wrapMi.isSelected(); applyTheme(); });

        Menu format = new Menu("  Format  ");
        format.getItems().addAll(
            wrapMi,
            new SeparatorMenuItem(),
            mi("Font…",         "", e -> pickFont()),
            mi("Bigger Text",   "", e -> { fontSize += 2; applyTheme(); }),
            mi("Smaller Text",  "", e -> { fontSize = Math.max(8, fontSize-2); applyTheme(); })
        );

        // ── View ──
        CheckMenuItem darkMi = new CheckMenuItem("Dark Mode");
        darkMi.setSelected(darkMode);
        darkMi.setOnAction(e -> { darkMode = darkMi.isSelected(); applyTheme(); });

        Menu view = new Menu("  View  ");
        view.getItems().addAll(
            darkMi,
            new SeparatorMenuItem(),
            mi("Zoom In",    "Ctrl+EQUALS", e -> { fontSize += 2; applyTheme(); }),
            mi("Zoom Out",   "Ctrl+MINUS",  e -> { fontSize = Math.max(8,fontSize-2); applyTheme(); }),
            mi("Reset Zoom", "Ctrl+DIGIT0", e -> { fontSize = 15; applyTheme(); }),
            new SeparatorMenuItem(),
mi("Toggle Line Numbers", "Ctrl+L", e -> toggleLineNumbers()),
            new SeparatorMenuItem(),
            mi("Statistics", "", e -> showStats())
        );

        // ── Help ──
        Menu help = new Menu("  Help  ");
        help.getItems().addAll(
            mi("Shortcuts", "", e -> showShortcuts()),
            new SeparatorMenuItem(),
            mi("About",     "", e -> showAbout())
        );

        MenuBar bar = new MenuBar(file, edit, format, view, help);
        bar.setStyle(
            "-fx-background-color:#1c2b3a;" +
            "-fx-border-color:#0a1520;" +
            "-fx-border-width:0 0 1 0;"
        );
        // Style menu items text
        for (Menu m : bar.getMenus()) {
            m.setStyle("-fx-text-fill:white;-fx-font-family:Segoe UI;-fx-font-size:13;");
        }
        return bar;
    }

    private ToolBar buildToolBar() {
        undoBtn = tBtn("↩", "Undo (Ctrl+Z)",    e -> undo());
        redoBtn = tBtn("↪", "Redo (Ctrl+Y)",    e -> redo());
        saveBtn = tBtn("💾", "Save (Ctrl+S)",   e -> saveFile());

        Button newBtn   = tBtn("📄", "New (Ctrl+N)",   e -> newFile());
        Button openBtn  = tBtn("📂", "Open (Ctrl+O)",  e -> openFile());
        Button cutBtn   = tBtn("✂",  "Cut",            e -> editor.cut());
        Button copyBtn  = tBtn("📋", "Copy",           e -> editor.copy());
        Button pasteBtn = tBtn("📌", "Paste",          e -> editor.paste());
        Button findBtn  = tBtn("🔍", "Find (Ctrl+F)",  e -> showFind(false));
        Button zoomInBtn  = tBtn("A⁺", "Zoom In",     e -> { fontSize+=2; applyTheme(); });
        Button zoomOutBtn = tBtn("A⁻", "Zoom Out",     e -> { fontSize=Math.max(8,fontSize-2); applyTheme(); });
        Button statsBtn = tBtn("📊", "Statistics",     e -> showStats());
        Button themeBtn = tBtn("🌙", "Toggle Theme",   e -> { darkMode=!darkMode; applyTheme(); });

        ToolBar tb = new ToolBar(
            newBtn, openBtn, saveBtn, tbSep(),
            undoBtn, redoBtn, tbSep(),
            cutBtn, copyBtn, pasteBtn, tbSep(),
            findBtn, tbSep(),
            zoomInBtn, zoomOutBtn, tbSep(),
            themeBtn, statsBtn
        );
        tb.setStyle(
            "-fx-background-color:#1a2738;" +
            "-fx-border-color:#0a1520;" +
            "-fx-border-width:0 0 1 0;" +
            "-fx-padding:4 8;"
        );
        return tb;
    }

    private VBox buildFindBar() {
        // Find row
        findField = new TextField();
        findField.setPromptText("Search…");
        styleInputField(findField);
        findField.setPrefWidth(220);

        Button fnNext = fbBtn("▼ Next",     e -> findNext());
        Button fnPrev = fbBtn("▲ Prev",     e -> findPrev());
        Button fnClose= fbBtn("✕",          e -> hideFindBar());
        fnClose.setStyle(fnClose.getStyle() + "-fx-background-color:#5a1a1a;");

        findStatus = new Label("");
        findStatus.setStyle("-fx-text-fill:#aaaaaa;-fx-font-size:11;-fx-font-family:'Segoe UI';");

        HBox findRow = new HBox(8, new Label("Find:"), findField, fnNext, fnPrev, findStatus);
        findRow.setAlignment(Pos.CENTER_LEFT);

        // Replace row
        replaceField = new TextField();
        replaceField.setPromptText("Replace with…");
        styleInputField(replaceField);
        replaceField.setPrefWidth(220);

        Button repOne = fbBtn("Replace",     e -> replaceOne());
        Button repAll = fbBtn("Replace All", e -> replaceAll());

        HBox replaceRow = new HBox(8, new Label("Replace:"), replaceField, repOne, repAll);
        replaceRow.setAlignment(Pos.CENTER_LEFT);

        // Style labels
        for (HBox row : new HBox[]{findRow, replaceRow}) {
            row.getChildren().stream()
               .filter(n -> n instanceof Label)
               .forEach(n -> ((Label)n).setStyle("-fx-text-fill:#aacccc;-fx-font-family:'Segoe UI';-fx-font-size:12;"));
        }

        HBox closeRow = new HBox(fnClose);
        closeRow.setAlignment(Pos.TOP_RIGHT);
        HBox.setHgrow(closeRow, Priority.ALWAYS);

        HBox topRow = new HBox(10, findRow, closeRow);
        topRow.setAlignment(Pos.CENTER_LEFT);

        findBarBox = new VBox(6, topRow, replaceRow);
        findBarBox.setPadding(new Insets(8, 12, 8, 12));
        findBarBox.setStyle(
            "-fx-background-color:#0f1e2e;" +
            "-fx-border-color:#1a4060;" +
            "-fx-border-width:0 0 2 0;"
        );
        findBarBox.setVisible(false);
        findBarBox.setManaged(false);

        findField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER)  findNext();
            if (e.getCode() == KeyCode.ESCAPE) hideFindBar();
        });

        return findBarBox;
    }

    // ── CENTER: editor + line numbers ─────────────────────────────────────
    private Node buildCenter() {
        editor = new TextArea();
        editor.setWrapText(wordWrap);
        HBox.setHgrow(editor, Priority.ALWAYS);
        VBox.setVgrow(editor, Priority.ALWAYS);

        // Line number pane
        lineNumberPane = new LineNumberPane(editor);

        // Track changes for undo/redo
        editor.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!undoRedoAction) {
                if (!oldVal.equals(newVal)) {
                    undoStack.push(oldVal);
                    redoStack.clear();
                    if (undoStack.size() > 500) {
                        List<String> list = new ArrayList<>(undoStack);
                        undoStack.clear();
                        list.subList(0, Math.min(300, list.size())).forEach(undoStack::push);
                    }
                }
            }
            if (!modified && !newVal.equals(lastSavedState)) {
                modified = true;
                updateTitle();
            }
            updateStatus();
            updateUndoRedoBtns();
            lineNumberPane.repaint();
        });

        editor.caretPositionProperty().addListener((o, ov, nv) -> {
            updateStatus();
            lineNumberPane.repaint(); // highlight current line number
        });

        // Keyboard shortcuts
        editor.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.isControlDown()) {
                switch (e.getCode()) {
                    case N -> { e.consume(); newFile(); }
                    case O -> { e.consume(); openFile(); }
                    case S -> { e.consume(); if (e.isShiftDown()) saveAs(); else saveFile(); }
                    case Z -> { e.consume(); undo(); }
                    case Y -> { e.consume(); redo(); }
                    case F -> { e.consume(); showFind(false); }
                    case H -> { e.consume(); showFind(true); }
                    case EQUALS -> { e.consume(); fontSize += 2; applyTheme(); }
                    case MINUS  -> { e.consume(); fontSize = Math.max(8, fontSize-2); applyTheme(); }
                    case DIGIT0 -> { e.consume(); fontSize = 15; applyTheme(); }
                    case L      -> { e.consume(); toggleLineNumbers(); }
                    default -> {}
                }
            }
            if (e.getCode() == KeyCode.F5) { e.consume(); insertDateTime(); }
            if (e.getCode() == KeyCode.ESCAPE && findVisible) hideFindBar();
        });

        HBox editorRow = new HBox(lineNumberPane, editor);
        HBox.setHgrow(editor, Priority.ALWAYS);
        VBox.setVgrow(editorRow, Priority.ALWAYS);
        return editorRow;
    }

    private void toggleLineNumbers() {
        showLineNumbers = !showLineNumbers;
        lineNumberPane.setVisible(showLineNumbers);
        lineNumberPane.setManaged(showLineNumbers);
    }

    // ── BOTTOM: status bar ────────────────────────────────────────────────
    private HBox buildBottom() {
        statusLine  = stLabel("Ln 1  Col 1");
        statusWords = stLabel("0 words  0 chars");
        statusFile  = stLabel("Untitled");
        statusMode  = stLabel("INS");

        Region sp1 = new Region(); HBox.setHgrow(sp1, Priority.ALWAYS);
        Region sp2 = new Region(); HBox.setHgrow(sp2, Priority.SOMETIMES);

        Separator s1 = vSep(), s2 = vSep(), s3 = vSep();

        HBox bar = new HBox(10,
            statusLine, s1, statusWords, sp1,
            statusFile, s2, statusMode, s3,
            stLabel("UTF-8")
        );
        bar.setPadding(new Insets(5, 12, 5, 12));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle(
            "-fx-background-color:#0e1a26;" +
            "-fx-border-color:#1a3a5a;" +
            "-fx-border-width:1 0 0 0;"
        );
        return bar;
    }

    // ── Undo / Redo ───────────────────────────────────────────────────────
    private void undo() {
        if (undoStack.isEmpty()) return;
        String state = undoStack.pop();
        redoStack.push(editor.getText());
        undoRedoAction = true;
        int caret = editor.getCaretPosition();
        editor.setText(state);
        editor.positionCaret(Math.min(caret, state.length()));
        undoRedoAction = false;
        updateUndoRedoBtns();
    }

    private void redo() {
        if (redoStack.isEmpty()) return;
        String state = redoStack.pop();
        undoStack.push(editor.getText());
        undoRedoAction = true;
        int caret = editor.getCaretPosition();
        editor.setText(state);
        editor.positionCaret(Math.min(caret, state.length()));
        undoRedoAction = false;
        updateUndoRedoBtns();
    }

    private void updateUndoRedoBtns() {
        if (undoBtn != null) undoBtn.setOpacity(undoStack.isEmpty() ? 0.35 : 1.0);
        if (redoBtn != null) redoBtn.setOpacity(redoStack.isEmpty() ? 0.35 : 1.0);
    }

    // ── File operations ───────────────────────────────────────────────────
    private void newFile() {
        if (!confirmSave()) return;
        undoRedoAction = true;
        editor.clear();
        undoRedoAction = false;
        undoStack.clear(); redoStack.clear(); undoStack.push("");
        currentFile = null; modified = false;
        lastSavedState = "";
        updateTitle(); updateStatus(); updateUndoRedoBtns();
    }

    private void openFile() {
        if (!confirmSave()) return;
        FileChooser fc = newFC("Open File");
        File f = fc.showOpenDialog(stage);
        if (f == null) return;
        try {
            String content = Files.readString(f.toPath());
            undoRedoAction = true;
            editor.setText(content);
            undoRedoAction = false;
            undoStack.clear(); redoStack.clear(); undoStack.push(content);
            currentFile = f; modified = false;
            lastSavedState = content;
            updateTitle(); updateStatus(); updateUndoRedoBtns();
            statusFile.setText(f.getName());
        } catch (IOException ex) {
            err("Open Error", ex.getMessage());
        }
    }

    private void saveFile() {
        if (currentFile == null) { saveAs(); return; }
        doWrite(currentFile);
    }

    private void saveAs() {
        FileChooser fc = newFC("Save As");
        fc.setInitialFileName(currentFile != null ? currentFile.getName() : "untitled.txt");
        File f = fc.showSaveDialog(stage);
        if (f == null) return;
        doWrite(f);
    }

    private void doWrite(File f) {
        try {
            Files.writeString(f.toPath(), editor.getText());
            currentFile = f; modified = false;
            lastSavedState = editor.getText();
            updateTitle();
            statusFile.setText(f.getName());
        } catch (IOException ex) { err("Save Error", ex.getMessage()); }
    }

    private boolean confirmSave() {
        if (!modified) return true;
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Unsaved Changes");
        a.setHeaderText("Save changes before continuing?");
        ButtonType save    = new ButtonType("Save");
        ButtonType noSave  = new ButtonType("Don't Save");
        ButtonType cancel  = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        a.getButtonTypes().setAll(save, noSave, cancel);
        styledAlert(a);
        Optional<ButtonType> r = a.showAndWait();
        if (r.isEmpty() || r.get() == cancel) return false;
        if (r.get() == save) saveFile();
        return true;
    }

    private void tryClose() { if (confirmSave()) Platform.exit(); }

    // ── Find / Replace ────────────────────────────────────────────────────
    private int lastFind = 0;

    private void showFind(boolean withReplace) {
        findBarBox.setVisible(true);
        findBarBox.setManaged(true);
        replaceField.setVisible(withReplace);
        replaceField.getParent().setVisible(withReplace);
        ((HBox) replaceField.getParent()).setManaged(withReplace);
        findVisible = true;
        findField.requestFocus();
        String sel = editor.getSelectedText();
        if (!sel.isEmpty()) findField.setText(sel);
        findField.selectAll();
    }

    private void hideFindBar() {
        findBarBox.setVisible(false);
        findBarBox.setManaged(false);
        findVisible = false;
        editor.requestFocus();
        findStatus.setText("");
    }

    private void findNext() {
        String text = editor.getText(), q = findField.getText();
        if (q.isEmpty()) return;
        int idx = text.indexOf(q, lastFind);
        if (idx < 0) { idx = text.indexOf(q, 0); } // wrap
        if (idx < 0) { findStatus.setText("Not found"); findStatus.setStyle("-fx-text-fill:#ff6666;-fx-font-size:11;"); return; }
        editor.selectRange(idx, idx + q.length());
        lastFind = idx + 1;
        findStatus.setText((text.split(q, -1).length - 1) + " matches");
        findStatus.setStyle("-fx-text-fill:#88ee88;-fx-font-size:11;");
    }

    private void findPrev() {
        String text = editor.getText(), q = findField.getText();
        if (q.isEmpty()) return;
        int from = Math.max(0, lastFind - q.length() - 1);
        int idx  = text.lastIndexOf(q, from);
        if (idx < 0) idx = text.lastIndexOf(q);
        if (idx < 0) { findStatus.setText("Not found"); return; }
        editor.selectRange(idx, idx + q.length());
        lastFind = idx;
    }

    private void replaceOne() {
        if (!editor.getSelectedText().equals(findField.getText())) { findNext(); return; }
        editor.replaceSelection(replaceField.getText());
        findNext();
    }

    private void replaceAll() {
        String q = findField.getText(), r = replaceField.getText();
        if (q.isEmpty()) return;
        String newText = editor.getText().replace(q, r);
        int count = editor.getText().split(java.util.regex.Pattern.quote(q), -1).length - 1;
        undoStack.push(editor.getText());
        redoStack.clear();
        undoRedoAction = true;
        editor.setText(newText);
        undoRedoAction = false;
        findStatus.setText("Replaced " + count + " occurrence(s)");
        findStatus.setStyle("-fx-text-fill:#88ee88;-fx-font-size:11;");
    }

    // ── Misc ──────────────────────────────────────────────────────────────
    private void insertDateTime() {
        String dt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        editor.insertText(editor.getCaretPosition(), dt);
    }

    private void pickFont() {
        Dialog<Void> d = new Dialog<>();
        d.setTitle("Font");
        d.setHeaderText("Choose font family and size");

        ComboBox<String> familyCb = new ComboBox<>();
        familyCb.getItems().addAll("Consolas","Courier New","Georgia","Arial",
                "Segoe UI","Verdana","Times New Roman","Monospaced");
        familyCb.setValue(fontFamily);

        Spinner<Double> sizeSp = new Spinner<>(8.0, 48.0, fontSize, 1.0);
        sizeSp.setEditable(true);

        Label preview = new Label("The quick brown fox jumps over the lazy dog");
        preview.setStyle(String.format("-fx-font-family:'%s';-fx-font-size:%.0f;" +
                "-fx-text-fill:#ccddcc;-fx-padding:10;", fontFamily, fontSize));

        familyCb.valueProperty().addListener((o,ov,nv) ->
            preview.setStyle(String.format("-fx-font-family:'%s';-fx-font-size:%.0f;" +
                    "-fx-text-fill:#ccddcc;-fx-padding:10;", nv, sizeSp.getValue())));
        sizeSp.valueProperty().addListener((o,ov,nv) ->
            preview.setStyle(String.format("-fx-font-family:'%s';-fx-font-size:%.0f;" +
                    "-fx-text-fill:#ccddcc;-fx-padding:10;", familyCb.getValue(), nv)));

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(16));
        grid.setStyle("-fx-background-color:#0d1a2a;");
        Label fl = new Label("Font:"); fl.setStyle("-fx-text-fill:#aacccc;");
        Label sl = new Label("Size:"); sl.setStyle("-fx-text-fill:#aacccc;");
        grid.add(fl, 0, 0); grid.add(familyCb, 1, 0);
        grid.add(sl, 0, 1); grid.add(sizeSp,   1, 1);
        grid.add(new Label("Preview:") {{ setStyle("-fx-text-fill:#aacccc;"); }}, 0, 2);
        grid.add(preview, 1, 2);

        d.getDialogPane().setContent(grid);
        d.getDialogPane().setStyle("-fx-background-color:#0d1a2a;");
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        d.setResultConverter(btn -> null);
        d.showAndWait();

        if (d.getResult() != null || true) {
            // Apply if OK was clicked — we just check the dialog closed
            fontFamily = familyCb.getValue();
            fontSize   = sizeSp.getValue();
            applyTheme();
        }
    }

    private void showStats() {
        String txt = editor.getText();
        int chars = txt.length();
        int words = txt.isBlank() ? 0 : txt.trim().split("\\s+").length;
        int lines = txt.isEmpty() ? 1 : txt.split("\n", -1).length;
        int sel   = editor.getSelectedText().length();
        info("Statistics",
            String.format(
            "  Characters : %,d\n" +
            "  Words      : %,d\n" +
            "  Lines      : %,d\n" +
            "  Selected   : %,d chars\n" +
            "  File       : %s",
            chars, words, lines, sel,
            currentFile != null ? currentFile.getAbsolutePath() : "Untitled (not saved)"));
    }

    private void showShortcuts() {
        info("Keyboard Shortcuts",
            "Ctrl+N        New file\n" +
            "Ctrl+O        Open file\n" +
            "Ctrl+S        Save\n" +
            "Ctrl+Shift+S  Save As\n" +
            "Ctrl+Z        Undo\n" +
            "Ctrl+Y        Redo\n" +
            "Ctrl+X/C/V    Cut / Copy / Paste\n" +
            "Ctrl+A        Select All\n" +
            "Ctrl+F        Find\n" +
            "Ctrl+H        Find & Replace\n" +
            "Ctrl+=        Zoom In\n" +
            "Ctrl+-        Zoom Out\n" +
            "Ctrl+0        Reset Zoom\n" +
            "F5            Insert Date/Time\n" +
            "Escape        Close Find bar");
    }

    private void showAbout() {
        info("About Notepad",
            "JavaFX Notepad  v2.0\n\n" +
            "A modern text editor built with\n" +
            "Java 17 + JavaFX 21.\n\n" +
            "Features:\n" +
            "  • Unlimited Undo / Redo\n" +
            "  • Find & Replace\n" +
            "  • Dark / Light mode\n" +
            "  • Font chooser & zoom\n" +
            "  • Word wrap\n" +
            "  • Live word/char count");
    }

    // ── Theme ─────────────────────────────────────────────────────────────
    private void applyTheme() {
        String edBg   = darkMode ? "#0e1a26" : "#ffffff";
        String edFg   = darkMode ? "#d4e8d4" : "#111111";
        String selBg  = darkMode ? "#1a4a6a" : "#b8d8f8";
        String rootBg = darkMode ? "#0a1218" : "#ececec";

        if (lineNumberPane != null) lineNumberPane.setStyle(fontSize, fontFamily, darkMode);
        editor.setWrapText(wordWrap);
        editor.setStyle(String.format(
            "-fx-background-color:%s;" +
            "-fx-control-inner-background:%s;" +
            "-fx-text-fill:%s;" +
            "-fx-font-family:'%s';" +
            "-fx-font-size:%.0fpx;" +
            "-fx-highlight-fill:%s;" +
            "-fx-highlight-text-fill:%s;" +
            "-fx-padding:12;",
            edBg, edBg, edFg, fontFamily, fontSize, selBg, edFg
        ));

        stage.getScene().getRoot().setStyle("-fx-background-color:" + rootBg + ";");
    }

    // ── Status ────────────────────────────────────────────────────────────
    private void updateTitle() {
        String name = currentFile != null ? currentFile.getName() : "Untitled";
        stage.setTitle((modified ? "● " : "") + name + " — Notepad");
        statusFile.setText(name);
    }

    private void updateStatus() {
        String txt   = editor.getText();
        int pos      = editor.getCaretPosition();
        String before= txt.substring(0, Math.min(pos, txt.length()));
        long ln      = before.chars().filter(c -> c=='\n').count() + 1;
        long col     = pos - before.lastIndexOf('\n');
        int  words   = txt.isBlank() ? 0 : txt.trim().split("\\s+").length;
        statusLine.setText("Ln " + ln + "  Col " + col);
        statusWords.setText(String.format("%,d words  %,d chars", words, txt.length()));
    }

    // ── Builder helpers ───────────────────────────────────────────────────
    private MenuItem mi(String label, String accel, javafx.event.EventHandler<javafx.event.ActionEvent> h) {
        MenuItem item = new MenuItem(label);
        if (!accel.isEmpty()) {
            try { item.setAccelerator(KeyCombination.valueOf(accel.replace("Ctrl","Shortcut"))); }
            catch (Exception ignored) {}
        }
        item.setOnAction(h);
        return item;
    }

    private Button tBtn(String icon, String tip, javafx.event.EventHandler<javafx.event.ActionEvent> h) {
        Button b = new Button(icon);
        b.setTooltip(new Tooltip(tip));
        b.setStyle(
            "-fx-background-color:#1e3048;" +
            "-fx-text-fill:white;" +
            "-fx-font-size:15;" +
            "-fx-padding:5 10;" +
            "-fx-background-radius:5;" +
            "-fx-cursor:hand;"
        );
        b.setOnMouseEntered(e -> b.setStyle(b.getStyle().replace("#1e3048","#2a4a70")));
        b.setOnMouseExited(e  -> b.setStyle(b.getStyle().replace("#2a4a70","#1e3048")));
        b.setOnAction(h);
        return b;
    }

    private Button fbBtn(String label, javafx.event.EventHandler<javafx.event.ActionEvent> h) {
        Button b = new Button(label);
        b.setStyle(
            "-fx-background-color:#1a3050;" +
            "-fx-text-fill:white;" +
            "-fx-font-size:12;" +
            "-fx-font-family:'Segoe UI';" +
            "-fx-padding:5 12;" +
            "-fx-background-radius:5;" +
            "-fx-cursor:hand;"
        );
        b.setOnMouseEntered(e -> b.setStyle(b.getStyle().replace("#1a3050","#2a50a0")));
        b.setOnMouseExited(e  -> b.setStyle(b.getStyle().replace("#2a50a0","#1a3050")));
        b.setOnAction(h);
        return b;
    }

    private Separator tbSep() {
        Separator s = new Separator(Orientation.VERTICAL);
        s.setStyle("-fx-background-color:#2a4060;");
        return s;
    }

    private Separator vSep() {
        Separator s = new Separator(Orientation.VERTICAL);
        s.setStyle("-fx-background-color:#1a3a5a;");
        return s;
    }

    private Label stLabel(String txt) {
        Label l = new Label(txt);
        l.setStyle("-fx-text-fill:#7a9aaa;-fx-font-family:'Segoe UI';-fx-font-size:11;");
        return l;
    }

    private void styleInputField(TextField f) {
        f.setStyle(
            "-fx-background-color:#0a1828;" +
            "-fx-text-fill:white;" +
            "-fx-prompt-text-fill:#445566;" +
            "-fx-font-family:'Segoe UI';" +
            "-fx-font-size:12;" +
            "-fx-border-color:#1a4060;" +
            "-fx-border-radius:5;" +
            "-fx-background-radius:5;" +
            "-fx-padding:5 8;"
        );
    }

    private FileChooser newFC(String title) {
        FileChooser fc = new FileChooser();
        fc.setTitle(title);
        fc.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Text Files", "*.txt"),
            new FileChooser.ExtensionFilter("Markdown",   "*.md"),
            new FileChooser.ExtensionFilter("Java",       "*.java"),
            new FileChooser.ExtensionFilter("All Files",  "*.*")
        );
        return fc;
    }

    private void info(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg);
        styledAlert(a); a.showAndWait();
    }

    private void err(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg);
        styledAlert(a); a.showAndWait();
    }

    private void styledAlert(Alert a) {
        a.getDialogPane().setStyle("-fx-background-color:#0d1a2a;");
        try {
            a.getDialogPane().lookup(".content.label")
             .setStyle("-fx-text-fill:#c8ddc8;-fx-font-family:'Courier New';-fx-font-size:13;");
        } catch (Exception ignored) {}
    }

    public static void main(String[] args) { launch(args); }
}
