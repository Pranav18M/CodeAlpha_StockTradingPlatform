// Main.java
// Entry point — boot sequence, menu, all user interactions

import java.util.Scanner;

public class Main {

    static Scanner scanner = new Scanner(System.in);
    static Market  market  = new Market();
    static User    user    = new User("Trader");

    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));

        bootSequence();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = getIntInput("  ► Enter choice: ");

            switch (choice) {
                case 1 -> market.displayMarket();
                case 2 -> handleBuy();
                case 3 -> handleSell();
                case 4 -> user.getPortfolio().displayPortfolio(market, user.getBalance());
                case 5 -> user.displayTransactionHistory();
                case 6 -> market.updatePrices();
                case 7 -> user.getPortfolio().displayPerformance(market, user.getStartingBalance(), user.getBalance());
                case 8 -> handleSearch();
                case 9 -> {
                    exitSequence();
                    running = false;
                }
                default -> System.out.println("\n  " + ConsoleUI.BRIGHT_RED + "Invalid choice. Enter 1-9." + ConsoleUI.RESET + "\n");
            }
        }
        scanner.close();
    }

    private static void bootSequence() {
        ConsoleUI.clearScreen();

        System.out.println(ConsoleUI.BRIGHT_GREEN);
        System.out.println("  ██████╗ ████████╗ ██████╗  ██████╗██╗  ██╗    ██████╗ ██████╗  ██████╗ ");
        System.out.println("  ██╔════╝╚══██╔══╝██╔═══██╗██╔════╝██║ ██╔╝    ██╔══██╗██╔══██╗██╔═══██╗");
        System.out.println("  ███████╗   ██║   ██║   ██║██║     █████╔╝     ██████╔╝██████╔╝██║   ██║");
        System.out.println("  ╚════██║   ██║   ██║   ██║██║     ██╔═██╗     ██╔═══╝ ██╔══██╗██║   ██║");
        System.out.println("  ███████║   ██║   ╚██████╔╝╚██████╗██║  ██╗    ██║     ██║  ██║╚██████╔╝");
        System.out.println("  ╚══════╝   ╚═╝    ╚═════╝  ╚═════╝╚═╝  ╚═╝   ╚═╝     ╚═╝  ╚═╝ ╚═════╝ ");
        System.out.println(ConsoleUI.RESET);
        System.out.println("  " + ConsoleUI.DIM + "NSE India Simulation  |  v2.0  |  CodeAlpha Internship Project" + ConsoleUI.RESET);
        System.out.println("  " + ConsoleUI.DIM + "Built with Java OOP  •  Real-time Simulation  •  P&L Analytics" + ConsoleUI.RESET);
        System.out.println();

        ConsoleUI.loadingBar("Connecting to market feed ", 20, 30);
        ConsoleUI.loadingBar("Loading stock data        ", 20, 20);
        ConsoleUI.loadingBar("Restoring your portfolio  ", 20, 25);
        System.out.println();

        FileManager.loadPortfolio(user);
        FileManager.loadTransactions(user);

        System.out.printf("  %s✔  Welcome back, %s!%s\n", ConsoleUI.BRIGHT_GREEN, user.getName(), ConsoleUI.RESET);
        System.out.printf("  %sCash Balance: %s₹%.2f%s\n",
            ConsoleUI.DIM, ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD, user.getBalance(), ConsoleUI.RESET);

        double netWorth = user.getBalance() + user.getPortfolio().calculateTotalValue(market);
        System.out.printf("  %sNet Worth:    %s₹%.2f%s\n\n",
            ConsoleUI.DIM, ConsoleUI.BRIGHT_CYAN + ConsoleUI.BOLD, netWorth, ConsoleUI.RESET);

        printTickerTape();
    }

    private static void printTickerTape() {
        System.out.print("  " + ConsoleUI.BG_BLACK + ConsoleUI.BRIGHT_WHITE + " LIVE MARKET " + ConsoleUI.RESET + "  ");
        for (Stock s : market.getStocks()) {
            double chg = s.getChange();
            String color = chg >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED;
            String arrow = chg >= 0 ? "▲" : "▼";
            System.out.print(ConsoleUI.BOLD + s.getSymbol() + ConsoleUI.RESET + " " +
                color + String.format("₹%.2f %s%.1f%% ", s.getPrice(), arrow, Math.abs(s.getChangePercent())) +
                ConsoleUI.RESET + ConsoleUI.DIM + " | " + ConsoleUI.RESET);
        }
        System.out.println("\n");
    }

    private static void printMenu() {
        double portfolioVal = user.getPortfolio().calculateTotalValue(market);
        double netWorth     = user.getBalance() + portfolioVal;

        System.out.println("  " + ConsoleUI.DIM + "─────────────────────────────────────────────────────────" + ConsoleUI.RESET);
        System.out.printf("  %sCash: %s₹%-14.2f%s  %sPortfolio: %s₹%-14.2f%s  %sNet Worth: %s₹%.2f%s\n",
            ConsoleUI.DIM, ConsoleUI.BRIGHT_CYAN + ConsoleUI.BOLD,   user.getBalance(), ConsoleUI.RESET,
            ConsoleUI.DIM, ConsoleUI.BRIGHT_BLUE + ConsoleUI.BOLD,   portfolioVal,      ConsoleUI.RESET,
            ConsoleUI.DIM, ConsoleUI.BRIGHT_YELLOW + ConsoleUI.BOLD, netWorth,          ConsoleUI.RESET);
        System.out.println("  " + ConsoleUI.DIM + "─────────────────────────────────────────────────────────" + ConsoleUI.RESET);

        System.out.println();
        System.out.println("  " + ConsoleUI.BOLD + ConsoleUI.BRIGHT_WHITE + "TRADING DESK" + ConsoleUI.RESET);
        menuItem("1", "View Live Market");
        menuItem("2", "Buy Stock");
        menuItem("3", "Sell Stock");
        System.out.println();
        System.out.println("  " + ConsoleUI.BOLD + ConsoleUI.BRIGHT_WHITE + "ANALYTICS" + ConsoleUI.RESET);
        menuItem("4", "Portfolio Holdings");
        menuItem("5", "Transaction History");
        menuItem("6", "Refresh Market Prices");
        menuItem("7", "Performance Dashboard");
        menuItem("8", "Search & Stock Info");
        System.out.println();
        menuItem("9", "Save & Exit");
        System.out.println();
    }

    private static void menuItem(String num, String label) {
        System.out.printf("  %s[%s]%s  %s%s%s\n",
            ConsoleUI.BRIGHT_CYAN, num, ConsoleUI.RESET,
            ConsoleUI.BRIGHT_WHITE, label, ConsoleUI.RESET);
    }

    private static void handleBuy() {
        market.displayMarket();

        System.out.print("\n  " + ConsoleUI.BRIGHT_CYAN + "Enter stock symbol: " + ConsoleUI.RESET);
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.findStock(symbol);
        if (stock == null) {
            System.out.printf("\n  %s✗ '%s' not found.%s\n\n", ConsoleUI.BRIGHT_RED, symbol, ConsoleUI.RESET);
            return;
        }

        stockInfoPanel(stock);

        System.out.printf("  %sMax shares you can buy: %s%d%s\n",
            ConsoleUI.DIM, ConsoleUI.BRIGHT_WHITE, (int)(user.getBalance() / stock.getPrice()), ConsoleUI.RESET);

        int qty = getIntInput("  " + ConsoleUI.BRIGHT_CYAN + "Quantity to buy: " + ConsoleUI.RESET);
        if (qty <= 0) {
            System.out.println("  " + ConsoleUI.BRIGHT_RED + "Quantity must be at least 1." + ConsoleUI.RESET + "\n");
            return;
        }

        double total = stock.getPrice() * qty;
        System.out.printf("\n  %sCONFIRM: Buy %d x %s @ ₹%.2f = ₹%.2f%s\n",
            ConsoleUI.BRIGHT_YELLOW, qty, stock.getSymbol(), stock.getPrice(), total, ConsoleUI.RESET);
        System.out.print("  " + ConsoleUI.DIM + "[Y] Confirm  [N] Cancel: " + ConsoleUI.RESET);
        String confirm = scanner.nextLine().trim();

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("  " + ConsoleUI.DIM + "Order cancelled." + ConsoleUI.RESET + "\n");
            return;
        }

        if (user.buyStock(stock, qty)) {
            FileManager.savePortfolio(user);
            FileManager.saveTransactions(user);
        }
    }

    private static void handleSell() {
        if (user.getPortfolio().isEmpty()) {
            System.out.println("\n  " + ConsoleUI.DIM + "Portfolio is empty. Buy some stocks first!" + ConsoleUI.RESET + "\n");
            return;
        }

        user.getPortfolio().displayPortfolio(market, user.getBalance());

        System.out.print("  " + ConsoleUI.BRIGHT_CYAN + "Enter stock symbol to sell: " + ConsoleUI.RESET);
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.findStock(symbol);
        if (stock == null) {
            System.out.printf("\n  %s✗ '%s' not found.%s\n\n", ConsoleUI.BRIGHT_RED, symbol, ConsoleUI.RESET);
            return;
        }

        int owned = user.getPortfolio().getQuantity(symbol);
        if (owned == 0) {
            System.out.printf("\n  %s✗ You don't own any %s shares.%s\n\n", ConsoleUI.BRIGHT_RED, symbol, ConsoleUI.RESET);
            return;
        }

        double avg = user.getPortfolio().getAvgBuyPrice(symbol);
        double pnlPerShare = stock.getPrice() - avg;
        System.out.printf("  %sOwned: %d  |  Avg Buy: ₹%.2f  |  Current: ₹%.2f  |  P&L/share: %s%+.2f%s%s\n\n",
            ConsoleUI.DIM, owned, avg, stock.getPrice(),
            pnlPerShare >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED,
            pnlPerShare, ConsoleUI.RESET, ConsoleUI.RESET);

        int qty = getIntInput("  " + ConsoleUI.BRIGHT_CYAN + "Quantity to sell: " + ConsoleUI.RESET);
        if (qty <= 0 || qty > owned) {
            System.out.printf("\n  %s✗ Invalid quantity.%s\n\n", ConsoleUI.BRIGHT_RED, ConsoleUI.RESET);
            return;
        }

        double total = stock.getPrice() * qty;
        System.out.printf("\n  %sCONFIRM: Sell %d x %s @ ₹%.2f = ₹%.2f%s\n",
            ConsoleUI.BRIGHT_YELLOW, qty, symbol, stock.getPrice(), total, ConsoleUI.RESET);
        System.out.print("  " + ConsoleUI.DIM + "[Y] Confirm  [N] Cancel: " + ConsoleUI.RESET);
        String confirm = scanner.nextLine().trim();

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("  " + ConsoleUI.DIM + "Order cancelled." + ConsoleUI.RESET + "\n");
            return;
        }

        if (user.sellStock(stock, qty)) {
            FileManager.savePortfolio(user);
            FileManager.saveTransactions(user);
        }
    }

    private static void handleSearch() {
        System.out.print("\n  " + ConsoleUI.BRIGHT_CYAN + "Enter stock symbol: " + ConsoleUI.RESET);
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.findStock(symbol);
        if (stock == null) {
            System.out.printf("\n  %s✗ '%s' not found.%s\n\n", ConsoleUI.BRIGHT_RED, symbol, ConsoleUI.RESET);
            return;
        }

        stockInfoPanel(stock);

        int owned = user.getPortfolio().getQuantity(symbol);
        if (owned > 0) {
            double avg     = user.getPortfolio().getAvgBuyPrice(symbol);
            double unrl    = (stock.getPrice() - avg) * owned;
            double unrlPct = avg > 0 ? ((stock.getPrice() - avg) / avg) * 100 : 0;
            System.out.println("  " + ConsoleUI.BOLD + ConsoleUI.BRIGHT_CYAN + "YOUR POSITION" + ConsoleUI.RESET);
            ConsoleUI.infoRow("Shares Owned:",   owned + " shares",                          ConsoleUI.BRIGHT_WHITE);
            ConsoleUI.infoRow("Avg Buy Price:",  String.format("₹%.2f", avg),                ConsoleUI.BRIGHT_WHITE);
            ConsoleUI.infoRow("Current Value:",  String.format("₹%.2f", stock.getPrice() * owned), ConsoleUI.BRIGHT_WHITE);
            ConsoleUI.infoRow("Unrealized P&L:", String.format("%+.2f  (%+.2f%%)", unrl, unrlPct),
                unrl >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED);
        } else {
            System.out.println("  " + ConsoleUI.DIM + "You don't own any shares of " + symbol + "." + ConsoleUI.RESET);
        }
        System.out.println();
    }

    private static void stockInfoPanel(Stock stock) {
        System.out.println();
        ConsoleUI.separator(ConsoleUI.BRIGHT_CYAN);
        System.out.printf("  %s%s%s  %s%s%s\n",
            ConsoleUI.BOLD + ConsoleUI.BRIGHT_WHITE, stock.getSymbol(), ConsoleUI.RESET,
            ConsoleUI.DIM, stock.getCompanyName(), ConsoleUI.RESET);
        System.out.printf("  %s  Sector: %s%s\n", ConsoleUI.DIM, stock.getSector(), ConsoleUI.RESET);
        ConsoleUI.separator(ConsoleUI.BRIGHT_CYAN);
        ConsoleUI.infoRow("Current Price:", String.format("₹%.2f", stock.getPrice()), ConsoleUI.BRIGHT_WHITE + ConsoleUI.BOLD);
        ConsoleUI.infoRow("Tick Change:",   ConsoleUI.formatChange(stock.getChange(), stock.getChangePercent()), "");
        ConsoleUI.infoRow("Day Change:",    ConsoleUI.colorValue(stock.getDayChangePercent(), "%.2f%%"), "");
        ConsoleUI.infoRow("Price Trend:",   stock.getSparkline(), ConsoleUI.BRIGHT_YELLOW);
        ConsoleUI.separator(ConsoleUI.BRIGHT_CYAN);
        System.out.println();
    }

    private static void exitSequence() {
        System.out.println();
        ConsoleUI.loadingBar("Saving portfolio data     ", 15, 20);
        FileManager.savePortfolio(user);
        FileManager.saveTransactions(user);
        ConsoleUI.loadingBar("Syncing transaction log   ", 15, 15);

        double finalNetWorth = user.getBalance() + user.getPortfolio().calculateTotalValue(market);
        double totalReturn   = finalNetWorth - user.getStartingBalance();

        System.out.println();
        System.out.printf("  %s✔  All data saved. See you next session, %s!%s\n\n",
            ConsoleUI.BRIGHT_GREEN, user.getName(), ConsoleUI.RESET);
        System.out.printf("  %sNet Worth: ₹%.2f  |  Total Return: %+.2f%s\n\n",
            ConsoleUI.DIM, finalNetWorth, totalReturn, ConsoleUI.RESET);
    }

    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  " + ConsoleUI.BRIGHT_RED + "Please enter a valid number." + ConsoleUI.RESET);
            }
        }
    }
}