# Advanced Programming Lab Exercises

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue?style=for-the-badge)
![Maven](https://img.shields.io/badge/Maven-3.8+-red?style=for-the-badge&logo=apache-maven)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

</div>

---

## 👤 Student Information

| Field        | Detail                  |
|--------------|-------------------------|
| **Name**     | Yidnekachew Zerihun     |
| **ID**       | ETS 1455/16             |
| **Course**   | Advanced Programming Lab|

---

## 📁 Projects Overview

This repository contains three fully functional desktop applications built using **Java 17** and **JavaFX 21** as part of the Advanced Programming Lab exercises.

---

## ♠️ Project 1 — Texas Hold'em Poker

A fully featured Texas Hold'em poker game with AI opponents and a casino-style UI.

### Features
- Full Texas Hold'em rules: Pre-Flop → Flop → Turn → River → Showdown
- 3 AI personalities: Conservative, Balanced, and Aggressive
- Animated card dealing and chip management
- Dealer button chip indicator
- Hand evaluation (Royal Flush down to High Card)
- Raise slider, All-In, Fold, Check, Call actions
- Game log and poker rules manual

### How to Run
```bash
cd poker-game
run.bat        # Windows
./run.sh       # Linux / macOS
```

---

## 💬 Project 2 — Multi-Client Chat Application

A real-time multi-client chat application built on Java TCP Sockets with a JavaFX UI.

### Features
- Server supports up to 20 simultaneous clients
- Real-time broadcast messaging to all connected clients
- Private whisper messaging (`/w username message`)
- Live online users list with join/leave notifications
- Server dashboard with connection log
- Emoji bar and chat bubbles UI

### How to Run
```bash
cd chat-app
run.bat        # Windows
./run.sh       # Linux / macOS
```
> Start the server first, then open multiple client windows to chat.

---

## 📝 Project 3 — JavaFX Notepad

A modern, feature-rich text editor with a clean dark UI.

### Features
- Unlimited Undo / Redo stack
- Find & Replace with match count
- **Line numbers** with current line highlight
- Word wrap toggle
- Font chooser with live preview
- Dark / Light mode
- Zoom in/out (Ctrl +/-)
- Live word and character count
- Insert Date/Time (F5)
- Open/Save with `.txt`, `.md`, `.java` support

### How to Run
```bash
cd notepad
run.bat        # Windows
./run.sh       # Linux / macOS
```

---

## 🛠️ Requirements

| Tool       | Minimum Version |
|------------|-----------------|
| Java JDK   | 17+             |
| Maven      | 3.8+            |

> Maven automatically downloads JavaFX on the first build — no manual setup needed.

---

## 📂 Repository Structure

```
advanced-programming-lab/
├── README.md
├── .gitignore
├── poker-game/
│   ├── pom.xml
│   ├── run.bat
│   ├── run.sh
│   └── src/main/java/com/poker/
│       ├── model/        (Card, Deck, Player)
│       ├── engine/       (GameEngine, HandEvaluator, AIEngine)
│       └── ui/           (GameTable, SetupScreen, HelpDialog)
├── chat-app/
│   ├── pom.xml
│   ├── run.bat
│   ├── run.sh
│   └── src/main/java/com/chat/
│       ├── model/        (ChatMessage)
│       ├── server/       (ChatServer, ClientHandler)
│       ├── client/       (ChatClient)
│       └── ui/           (LoginDialog, ServerWindow, ClientWindow)
└── notepad/
    ├── pom.xml
    ├── run.bat
    └── src/main/java/com/notepad/
        ├── NotepadApp.java
        └── LineNumberPane.java
```

---

## 🚀 Quick Start

```bash
# Clone the repository
git clone https://github.com/YOUR_USERNAME/advanced-programming-lab.git
cd advanced-programming-lab

# Run any project
cd poker-game && mvn clean javafx:run
cd chat-app   && mvn clean javafx:run
cd notepad    && mvn clean javafx:run
```

---

<div align="center">
  <sub>Advanced Programming Lab — Yidnekachew Zerihun &nbsp;|&nbsp; ETS 1455/16</sub>
</div>
