# 📈 Stock Trading Platform

> **CodeAlpha Java Internship — Task 2**
> A feature-rich console-based stock trading simulator built in pure Java.
> Trade NSE India stocks, track your portfolio P&L, and analyze performance — all from your terminal.

---

## 🖥️ What Does This Project Do?

This project simulates a real stock trading environment right inside your terminal.

You start with **₹1,00,000** virtual money and can:
- Browse 15 real NSE India stocks across 5 sectors
- Buy and sell stocks with order confirmation
- Watch prices update in real time with sparkline trends
- Track exactly how much profit or loss you've made
- See a full performance dashboard with bar charts
- All your data is **saved automatically** — nothing is lost when you close the app

---

## ✨ Features at a Glance

### 🎨 Visual Experience
- **Colored terminal output** — green for gains, red for losses, cyan for UI elements
- **ASCII art boot screen** with animated loading bars
- **Live ticker tape** showing all 15 stocks at startup
- **Sparkline charts** (`▁▂▄▇█`) showing price movement history per stock
- **Real-time balance bar** — Cash | Portfolio | Net Worth always visible in menu

### 📊 Trading Features
- View **15 NSE stocks** grouped by sector (Energy, Technology, Finance, Auto, Pharma)
- **Top Gainers & Top Losers** shown after every market view
- Buy stocks with **max shares hint** based on your balance
- **Order confirmation prompt** before every trade executes
- Sell stocks with instant P&L preview per share

### 📐 Analytics & Performance
| Feature | Description |
|---|---|
| Portfolio Holdings | Avg buy price, current price, unrealized P&L per stock |
| Transaction History | All buys/sells shown newest-first with realized P&L |
| Performance Dashboard | Net worth, total return %, win rate, bar charts |
| Stock Allocation Chart | Visual `█░░` bar showing % of portfolio per stock |
| Search & Stock Info | Look up any stock, see your position and P&L instantly |

### 💾 Data Persistence
- Portfolio saved to `data/portfolio.txt`
- Transactions saved to `data/transactions.txt`
- Everything reloads automatically on next launch

---

## 🗂️ Project Structure

```
CodeAlpha_StockTradingPlatform/
│
├── src/                        ← All Java source files
│   ├── Main.java               ← Entry point, menu, all user interactions
│   ├── ConsoleUI.java          ← ANSI colors, animations, formatting helpers
│   ├── Stock.java              ← Stock model with price history & sparklines
│   ├── Market.java             ← 15 stocks, price simulation, gainers/losers
│   ├── Portfolio.java          ← Holdings, cost basis, P&L calculations, charts
│   ├── User.java               ← Trader: balance, buy/sell logic, trade history
│   ├── Transaction.java        ← Buy/sell record with realized P&L & timestamp
│   └── FileManager.java        ← Save & load using BufferedReader/FileWriter
│
├── data/                       ← Auto-created on first run
│   ├── portfolio.txt           ← Stores balance, holdings, cost basis
│   └── transactions.txt        ← Stores full transaction log
│
├── out/                        ← Compiled .class files go here
│
└── README.md
```

---

## 🚀 How to Run

### Step 1 — Make sure Java is installed
```cmd
java -version
```
You need Java 11 or higher. Download from [https://www.oracle.com/java/](https://www.oracle.com/java/)

---

### Step 2 — Enable ₹ symbol support (Windows only)
```cmd
chcp 65001
```

---

### Step 3 — Create the output folder
```cmd
mkdir out
```

---

### Step 4 — Compile all files
```cmd
javac -d out src\ConsoleUI.java src\Stock.java src\Transaction.java src\Market.java src\Portfolio.java src\User.java src\FileManager.java src\Main.java
```

---

### Step 5 — Run the program
```cmd
java -cp out Main
```

> 💡 **Tip:** Always run `chcp 65001` first in a new terminal so the ₹ symbol displays correctly on Windows.

---

## 🎮 How to Use

Once the program starts, you'll see the animated boot screen and this menu:

```
  ─────────────────────────────────────────────────────────
  Cash: ₹100000.00      Portfolio: ₹0.00        Net Worth: ₹100000.00
  ─────────────────────────────────────────────────────────

  TRADING DESK
  [1]  View Live Market
  [2]  Buy Stock
  [3]  Sell Stock

  ANALYTICS
  [4]  Portfolio Holdings
  [5]  Transaction History
  [6]  Refresh Market Prices
  [7]  Performance Dashboard
  [8]  Search & Stock Info

  [9]  Save & Exit
```

### Quick Start Example:
1. Press `1` → View all 15 stocks and their current prices
2. Press `2` → Type `TCS` → Enter quantity `5` → Confirm with `Y`
3. Press `6` → Refresh market prices to simulate price movement
4. Press `7` → See your Performance Dashboard with P&L charts
5. Press `9` → Save and exit

---

## 📋 Available Stocks

| Symbol | Company | Sector |
|---|---|---|
| RELIANCE | Reliance Industries Ltd | Energy |
| ONGC | Oil & Natural Gas Corp | Energy |
| TCS | Tata Consultancy Services | Technology |
| INFY | Infosys Ltd | Technology |
| WIPRO | Wipro Ltd | Technology |
| HCLTECH | HCL Technologies Ltd | Technology |
| HDFC | HDFC Bank Ltd | Finance |
| SBIN | State Bank of India | Finance |
| BAJFINANCE | Bajaj Finance Ltd | Finance |
| ICICIBANK | ICICI Bank Ltd | Finance |
| TATAMOTORS | Tata Motors Ltd | Auto |
| MARUTI | Maruti Suzuki India Ltd | Auto |
| ADANIPORTS | Adani Ports & SEZ Ltd | Infrastructure |
| SUNPHARMA | Sun Pharmaceutical Ind | Pharma |
| DRREDDY | Dr. Reddy's Laboratories | Pharma |

---

## 🛠️ Technologies Used

- **Java 11+** — core language
- **OOP** — 8 well-structured classes with clear responsibilities
- **Collections** — `ArrayList`, `LinkedHashMap` for ordered data
- **File I/O** — `BufferedReader`, `BufferedWriter`, `FileWriter` for persistence
- **java.time** — `LocalDateTime` for transaction timestamps
- **ANSI Escape Codes** — for colored terminal output
- **java.util.Scanner** — for user input
- **Java Streams** — for filtering and sorting stock data

---

## 🏗️ OOP Design

| Class | Responsibility |
|---|---|
| `Stock` | Holds symbol, name, sector, price, history, sparkline generator |
| `Market` | Manages all 15 stocks, price simulation, sector display, gainers/losers |
| `Portfolio` | Tracks holdings, cost basis (avg buy price), unrealized & realized P&L |
| `Transaction` | Single buy/sell record — type, qty, price, P&L, timestamp |
| `User` | The trader — balance, buy/sell execution, transaction log |
| `FileManager` | Saves and loads all data using File I/O |
| `ConsoleUI` | All ANSI colors, loading bars, separators, formatting helpers |
| `Main` | Menu loop, user input handling, boot sequence, exit sequence |

---

## 📸 Sample Output

```
  ██████╗ ████████╗ ██████╗  ██████╗██╗  ██╗    ██████╗ ██████╗  ██████╗
  ...
  NSE India Simulation  |  v2.0  |  CodeAlpha Internship Project

  Connecting to market feed  [████████████████████] DONE
  Loading stock data         [████████████████████] DONE
  Restoring your portfolio   [████████████████████] DONE

  ✔  Welcome back, Trader!
  Cash Balance: ₹64994.25
  Net Worth:    ₹100042.85

  ── TECHNOLOGY ──
  TCS    Tata Consultancy Services   ₹3955.42   +34.67 (+0.88%)   ▁▂▄█
  INFY   Infosys Ltd                 ₹1527.15   -13.05 (-0.85%)   █▄▂▁

  TOP GAINERS              TOP LOSERS
  MARUTI       +1.20%      DRREDDY      -1.40%
  TCS          +0.88%      WIPRO        -1.06%
```

---

## 🔮 Future Improvements

- [ ] Auto price refresh every N seconds (background thread)
- [ ] Price alert — notify when a stock crosses a target price
- [ ] Multiple user profiles with separate portfolios
- [ ] Export transaction history to CSV file
- [ ] Candlestick-style ASCII chart for price history
- [ ] News simulation — random headlines that move specific stocks
- [ ] GUI version using JavaFX or Swing

---

## 👨‍💻 About This Project

Built as part of the **CodeAlpha Java Development Internship — Task 2**.

This was a great project to go deep on Java OOP design — separating responsibilities cleanly across 8 classes, managing state with collections, persisting data with File I/O, and making the whole thing feel professional with ANSI terminal styling.

The most interesting part was building the cost basis tracking system in `Portfolio.java` — calculating average buy price across multiple purchases, then computing unrealized P&L per stock as market prices change.

---

## 📄 License

Open source — free to use, modify and learn from.

---

*Made with ☕ Java | CodeAlpha Internship 2026*
