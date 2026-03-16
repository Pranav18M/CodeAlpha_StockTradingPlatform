// Portfolio.java
// Tracks holdings, cost basis, realized/unrealized P&L, and performance analytics

import java.util.*;

public class Portfolio {

    private Map<String, Integer> holdings;
    private Map<String, Double> totalInvested;

    private double totalRealizedPnL;
    private int totalTradesWon;
    private int totalTradesLost;

    public Portfolio() {
        holdings      = new LinkedHashMap<>();
        totalInvested = new LinkedHashMap<>();
        totalRealizedPnL = 0;
        totalTradesWon   = 0;
        totalTradesLost  = 0;
    }

    public void addStock(String symbol, int quantity, double pricePerShare) {
        int    curQty      = holdings.getOrDefault(symbol, 0);
        double curInvested = totalInvested.getOrDefault(symbol, 0.0);
        holdings.put(symbol, curQty + quantity);
        totalInvested.put(symbol, curInvested + quantity * pricePerShare);
    }

    public void addStock(String symbol, int quantity) {
        holdings.put(symbol, holdings.getOrDefault(symbol, 0) + quantity);
    }

    public double removeStock(String symbol, int quantity) {
        int    curQty  = holdings.getOrDefault(symbol, 0);
        if (curQty < quantity) return Double.MIN_VALUE;

        double curInvested = totalInvested.getOrDefault(symbol, 0.0);
        double avgBuy      = curQty > 0 ? curInvested / curQty : 0;
        double costOfSold  = avgBuy * quantity;

        int remaining = curQty - quantity;
        if (remaining == 0) {
            holdings.remove(symbol);
            totalInvested.remove(symbol);
        } else {
            holdings.put(symbol, remaining);
            totalInvested.put(symbol, curInvested - costOfSold);
        }
        return costOfSold;
    }

    public void recordRealizedPnL(double pnl) {
        totalRealizedPnL += pnl;
        if (pnl >= 0) totalTradesWon++;
        else          totalTradesLost++;
    }

    public int getQuantity(String symbol) {
        return holdings.getOrDefault(symbol, 0);
    }

    public double getAvgBuyPrice(String symbol) {
        int qty = holdings.getOrDefault(symbol, 0);
        if (qty == 0) return 0;
        return totalInvested.getOrDefault(symbol, 0.0) / qty;
    }

    public boolean isEmpty() { return holdings.isEmpty(); }

    public Map<String, Integer> getHoldings()        { return holdings; }
    public Map<String, Double>  getTotalInvestedMap() { return totalInvested; }
    public double getTotalRealizedPnL()               { return totalRealizedPnL; }
    public void   setTotalRealizedPnL(double v)       { totalRealizedPnL = v; }

    public double calculateTotalValue(Market market) {
        double total = 0;
        for (Map.Entry<String, Integer> e : holdings.entrySet()) {
            Stock s = market.findStock(e.getKey());
            if (s != null) total += s.getPrice() * e.getValue();
        }
        return total;
    }

    public double calculateTotalInvested() {
        return totalInvested.values().stream().mapToDouble(d -> d).sum();
    }

    public void displayPortfolio(Market market, double balance) {
        if (holdings.isEmpty()) {
            System.out.println("\n  " + ConsoleUI.DIM + "Portfolio is empty — start trading!" + ConsoleUI.RESET);
            return;
        }
        ConsoleUI.sectionHeader("Your Portfolio");

        System.out.printf("  %s%-12s %-8s %-12s %-12s %-14s %-10s%s\n",
            ConsoleUI.BOLD + ConsoleUI.BRIGHT_CYAN,
            "SYMBOL", "QTY", "AVG BUY", "CUR PRICE", "VALUE", "UNRL P&L",
            ConsoleUI.RESET);
        ConsoleUI.thinSeparator(ConsoleUI.DIM);

        double totalValue  = 0;
        double totalInvAll = 0;

        for (Map.Entry<String, Integer> e : holdings.entrySet()) {
            String sym    = e.getKey();
            int    qty    = e.getValue();
            Stock  stock  = market.findStock(sym);
            if (stock == null) continue;

            double avg      = getAvgBuyPrice(sym);
            double curPrice = stock.getPrice();
            double value    = curPrice * qty;
            double invested = avg * qty;
            double unrlPnl  = value - invested;
            double unrlPct  = invested > 0 ? (unrlPnl / invested) * 100 : 0;

            totalValue  += value;
            totalInvAll += invested;

            String pnlStr = unrlPnl >= 0
                ? ConsoleUI.BRIGHT_GREEN + String.format("+₹%.2f(+%.1f%%)", unrlPnl, unrlPct) + ConsoleUI.RESET
                : ConsoleUI.BRIGHT_RED   + String.format("-₹%.2f(%.1f%%)",  Math.abs(unrlPnl), unrlPct) + ConsoleUI.RESET;

            String priceColor = curPrice >= avg ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED;

            System.out.printf("  %s%-12s%s %-8d %s%-12.2f%s %s%-12.2f%s %-14.2f %s\n",
                ConsoleUI.BOLD, sym, ConsoleUI.RESET,
                qty,
                ConsoleUI.DIM, avg, ConsoleUI.RESET,
                priceColor, curPrice, ConsoleUI.RESET,
                value,
                pnlStr);
        }

        ConsoleUI.thinSeparator(ConsoleUI.DIM);

        double totalUnrl    = totalValue - totalInvAll;
        double totalUnrlPct = totalInvAll > 0 ? (totalUnrl / totalInvAll) * 100 : 0;
        double netWorth     = balance + totalValue;

        System.out.printf("  %s%-20s%s ₹%-14.2f\n", ConsoleUI.BOLD, "Invested:", ConsoleUI.RESET, totalInvAll);
        System.out.printf("  %s%-20s%s ₹%-14.2f\n", ConsoleUI.BOLD, "Current Value:", ConsoleUI.RESET, totalValue);
        System.out.printf("  %s%-20s%s %s\n", ConsoleUI.BOLD, "Unrealized P&L:", ConsoleUI.RESET,
            ConsoleUI.colorValue(totalUnrl, "₹%.2f") + ConsoleUI.DIM +
            String.format("  (%.2f%%)", totalUnrlPct) + ConsoleUI.RESET);
        System.out.printf("  %s%-20s%s %s₹%.2f%s\n", ConsoleUI.BOLD, "Realized P&L:", ConsoleUI.RESET,
            totalRealizedPnL >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED,
            totalRealizedPnL, ConsoleUI.RESET);
        ConsoleUI.thinSeparator(ConsoleUI.DIM);
        System.out.printf("  %s%-20s%s %s₹%.2f%s\n",
            ConsoleUI.BOLD + ConsoleUI.BRIGHT_WHITE, "Net Worth:", ConsoleUI.RESET,
            ConsoleUI.BOLD + ConsoleUI.BRIGHT_YELLOW, netWorth, ConsoleUI.RESET);
        System.out.printf("  %s%-20s%s %s₹%.2f%s\n",
            ConsoleUI.BOLD, "Cash Balance:", ConsoleUI.RESET,
            ConsoleUI.BRIGHT_CYAN, balance, ConsoleUI.RESET);
        System.out.println();
    }

    public void displayPerformance(Market market, double startingBalance, double currentBalance) {
        ConsoleUI.sectionHeader("Performance Dashboard");

        double totalValue    = calculateTotalValue(market);
        double totalInvAll   = calculateTotalInvested();
        double unrealizedPnL = totalValue - totalInvAll;
        double netWorth      = currentBalance + totalValue;
        double totalReturn   = netWorth - startingBalance;
        double returnPct     = startingBalance > 0 ? (totalReturn / startingBalance) * 100 : 0;
        int    totalTrades   = totalTradesWon + totalTradesLost;
        double winRate       = totalTrades > 0 ? (totalTradesWon * 100.0 / totalTrades) : 0;

        System.out.println();
        printStatCard("Starting Capital",  String.format("₹%.2f", startingBalance),   ConsoleUI.BRIGHT_CYAN);
        printStatCard("Current Net Worth", String.format("₹%.2f", netWorth),           netWorth >= startingBalance ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED);
        printStatCard("Total Return",      String.format("%+.2f (%.2f%%)", totalReturn, returnPct), totalReturn >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED);
        printStatCard("Unrealized P&L",    String.format("%+.2f", unrealizedPnL),      unrealizedPnL >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED);
        printStatCard("Realized P&L",      String.format("%+.2f", totalRealizedPnL),   totalRealizedPnL >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED);
        printStatCard("Win Rate",          String.format("%.0f%%  (%dW / %dL)", winRate, totalTradesWon, totalTradesLost), winRate >= 50 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED);

        System.out.println();

        if (!holdings.isEmpty()) {
            System.out.println("  " + ConsoleUI.BOLD + ConsoleUI.BRIGHT_CYAN + "STOCK PERFORMANCE BREAKDOWN" + ConsoleUI.RESET);
            ConsoleUI.thinSeparator(ConsoleUI.DIM);

            double maxAbs = 1;
            for (String sym : holdings.keySet()) {
                Stock s = market.findStock(sym);
                if (s == null) continue;
                double pnl = Math.abs((s.getPrice() - getAvgBuyPrice(sym)) * holdings.get(sym));
                if (pnl > maxAbs) maxAbs = pnl;
            }

            for (Map.Entry<String, Integer> e : holdings.entrySet()) {
                String sym   = e.getKey();
                int    qty   = e.getValue();
                Stock  stock = market.findStock(sym);
                if (stock == null) continue;

                double avg  = getAvgBuyPrice(sym);
                double pnl  = (stock.getPrice() - avg) * qty;
                double pct  = avg > 0 ? ((stock.getPrice() - avg) / avg) * 100 : 0;
                int    bars = (int) (Math.abs(pnl) / maxAbs * 30);
                String bar  = (pnl >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED)
                               + "█".repeat(Math.max(1, bars)) + ConsoleUI.RESET;

                System.out.printf("  %s%-12s%s %s  %s%+.2f%%%s\n",
                    ConsoleUI.BOLD, sym, ConsoleUI.RESET, bar,
                    pnl >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED, pct, ConsoleUI.RESET);
            }
            System.out.println();
        }

        if (!holdings.isEmpty() && totalValue > 0) {
            System.out.println("  " + ConsoleUI.BOLD + ConsoleUI.BRIGHT_CYAN + "PORTFOLIO ALLOCATION" + ConsoleUI.RESET);
            ConsoleUI.thinSeparator(ConsoleUI.DIM);
            for (Map.Entry<String, Integer> e : holdings.entrySet()) {
                String sym   = e.getKey();
                Stock  stock = market.findStock(sym);
                if (stock == null) continue;
                double val   = stock.getPrice() * e.getValue();
                double alloc = (val / totalValue) * 100;
                int    filled = (int) (alloc / 2);
                System.out.printf("  %-12s %s%s%s%s  %.1f%%\n",
                    sym,
                    ConsoleUI.BRIGHT_BLUE, "█".repeat(filled),
                    ConsoleUI.DIM, "░".repeat(50 - filled),
                    alloc);
            }
            System.out.println();
        }
    }

    private void printStatCard(String label, String value, String color) {
        System.out.printf("  %s%-22s%s  %s%s%s\n",
            ConsoleUI.DIM, label + ":", ConsoleUI.RESET,
            ConsoleUI.BOLD + color, value, ConsoleUI.RESET);
    }
}