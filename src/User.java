// User.java
// Represents the trader — balance, portfolio, history and lifetime stats

import java.util.ArrayList;
import java.util.List;

public class User {

    private String name;
    private double balance;
    private double startingBalance;
    private Portfolio portfolio;
    private List<Transaction> transactionHistory;

    public User(String name) {
        this.name            = name;
        this.balance         = 100000.00;
        this.startingBalance = 100000.00;
        this.portfolio       = new Portfolio();
        this.transactionHistory = new ArrayList<>();
    }

    public User(String name, double balance, double startingBalance) {
        this.name            = name;
        this.balance         = balance;
        this.startingBalance = startingBalance;
        this.portfolio       = new Portfolio();
        this.transactionHistory = new ArrayList<>();
    }

    public boolean buyStock(Stock stock, int quantity) {
        double totalCost = stock.getPrice() * quantity;

        if (totalCost > balance) {
            System.out.println();
            System.out.printf("  %s✗ Insufficient Balance!%s\n", ConsoleUI.BRIGHT_RED + ConsoleUI.BOLD, ConsoleUI.RESET);
            System.out.printf("  %sNeed: ₹%.2f   Have: ₹%.2f%s\n\n",
                ConsoleUI.DIM, totalCost, balance, ConsoleUI.RESET);
            return false;
        }

        balance -= totalCost;
        portfolio.addStock(stock.getSymbol(), quantity, stock.getPrice());

        Transaction txn = new Transaction("BUY", stock.getSymbol(), quantity, stock.getPrice(), 0);
        transactionHistory.add(txn);

        System.out.println();
        System.out.printf("  %s✔  BUY ORDER EXECUTED%s\n", ConsoleUI.BRIGHT_GREEN + ConsoleUI.BOLD, ConsoleUI.RESET);
        System.out.printf("  %s%-20s%s %s x %d shares%s\n",
            ConsoleUI.DIM, "Stock:", ConsoleUI.RESET, ConsoleUI.BOLD + stock.getSymbol(), quantity, ConsoleUI.RESET);
        System.out.printf("  %s%-20s%s ₹%.2f per share\n", ConsoleUI.DIM, "Price:", ConsoleUI.RESET, stock.getPrice());
        System.out.printf("  %s%-20s%s %s₹%.2f%s\n", ConsoleUI.DIM, "Total Spent:", ConsoleUI.RESET, ConsoleUI.BRIGHT_RED, totalCost, ConsoleUI.RESET);
        System.out.printf("  %s%-20s%s %s₹%.2f%s\n\n", ConsoleUI.DIM, "Remaining Balance:", ConsoleUI.RESET, ConsoleUI.BRIGHT_CYAN, balance, ConsoleUI.RESET);
        return true;
    }

    public boolean sellStock(Stock stock, int quantity) {
        int owned = portfolio.getQuantity(stock.getSymbol());

        if (owned == 0) {
            System.out.printf("\n  %s✗ You don't own any %s shares.%s\n\n",
                ConsoleUI.BRIGHT_RED, stock.getSymbol(), ConsoleUI.RESET);
            return false;
        }
        if (quantity > owned) {
            System.out.printf("\n  %s✗ You only own %d shares of %s (tried to sell %d).%s\n\n",
                ConsoleUI.BRIGHT_RED, owned, stock.getSymbol(), quantity, ConsoleUI.RESET);
            return false;
        }

        double costBasis   = portfolio.removeStock(stock.getSymbol(), quantity);
        double saleValue   = stock.getPrice() * quantity;
        double realizedPnL = saleValue - costBasis;

        balance += saleValue;
        portfolio.recordRealizedPnL(realizedPnL);

        Transaction txn = new Transaction("SELL", stock.getSymbol(), quantity, stock.getPrice(), realizedPnL);
        transactionHistory.add(txn);

        String pnlColor = realizedPnL >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED;
        System.out.println();
        System.out.printf("  %s✔  SELL ORDER EXECUTED%s\n", ConsoleUI.BRIGHT_GREEN + ConsoleUI.BOLD, ConsoleUI.RESET);
        System.out.printf("  %s%-20s%s %s x %d shares%s\n",
            ConsoleUI.DIM, "Stock:", ConsoleUI.RESET, ConsoleUI.BOLD + stock.getSymbol(), quantity, ConsoleUI.RESET);
        System.out.printf("  %s%-20s%s ₹%.2f per share\n", ConsoleUI.DIM, "Sell Price:", ConsoleUI.RESET, stock.getPrice());
        System.out.printf("  %s%-20s%s %s₹%.2f%s\n", ConsoleUI.DIM, "Sale Value:", ConsoleUI.RESET, ConsoleUI.BRIGHT_GREEN, saleValue, ConsoleUI.RESET);
        System.out.printf("  %s%-20s%s %s%+.2f%s\n\n", ConsoleUI.DIM, "Realized P&L:", ConsoleUI.RESET, pnlColor, realizedPnL, ConsoleUI.RESET);
        return true;
    }

    public void displayTransactionHistory() {
        ConsoleUI.sectionHeader("Transaction History");
        if (transactionHistory.isEmpty()) {
            System.out.println("  " + ConsoleUI.DIM + "No transactions yet." + ConsoleUI.RESET);
            return;
        }
        for (int i = transactionHistory.size() - 1; i >= 0; i--) {
            System.out.println("  " + transactionHistory.get(i));
        }
        System.out.println();

        long buys  = transactionHistory.stream().filter(t -> t.getType().equals("BUY")).count();
        long sells = transactionHistory.stream().filter(t -> t.getType().equals("SELL")).count();
        System.out.printf("  %sTotal: %d   Buys: %d   Sells: %d%s\n\n",
            ConsoleUI.DIM, transactionHistory.size(), buys, sells, ConsoleUI.RESET);
    }

    public String   getName()            { return name; }
    public double   getBalance()         { return balance; }
    public double   getStartingBalance() { return startingBalance; }
    public Portfolio getPortfolio()      { return portfolio; }
    public List<Transaction> getTransactionHistory() { return transactionHistory; }

    public void setBalance(double b)         { balance = b; }
    public void setStartingBalance(double b) { startingBalance = b; }
    public void addTransaction(Transaction t){ transactionHistory.add(t); }
}