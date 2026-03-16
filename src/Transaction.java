// Transaction.java
// Stores every buy/sell event with full detail including realized profit

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    private String type;
    private String symbol;
    private int quantity;
    private double pricePerShare;
    private double totalAmount;
    private double realizedPnL;
    private String timestamp;

    public Transaction(String type, String symbol, int quantity, double pricePerShare, double realizedPnL) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.totalAmount = quantity * pricePerShare;
        this.realizedPnL = realizedPnL;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        this.timestamp = LocalDateTime.now().format(fmt);
    }

    public Transaction(String type, String symbol, int quantity, double pricePerShare, double realizedPnL, String timestamp) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.totalAmount = quantity * pricePerShare;
        this.realizedPnL = realizedPnL;
        this.timestamp = timestamp;
    }

    public String toFileString() {
        return type + "," + symbol + "," + quantity + "," + pricePerShare + "," + realizedPnL + "," + timestamp;
    }

    public String getType()          { return type; }
    public String getSymbol()        { return symbol; }
    public int getQuantity()         { return quantity; }
    public double getPricePerShare() { return pricePerShare; }
    public double getTotalAmount()   { return totalAmount; }
    public double getRealizedPnL()   { return realizedPnL; }
    public String getTimestamp()     { return timestamp; }

    @Override
    public String toString() {
        String typeColor = type.equals("BUY") ? ConsoleUI.BG_BLUE + ConsoleUI.BRIGHT_WHITE
                                              : ConsoleUI.BG_GREEN + ConsoleUI.BLACK;
        String pnlStr = "";
        if (type.equals("SELL")) {
            pnlStr = realizedPnL >= 0
                ? ConsoleUI.BRIGHT_GREEN + String.format("  P&L: +₹%.2f", realizedPnL) + ConsoleUI.RESET
                : ConsoleUI.BRIGHT_RED   + String.format("  P&L: ₹%.2f", realizedPnL)  + ConsoleUI.RESET;
        }
        return String.format("%s %s %s  %s%-12s%s  Qty:%-5d  ₹%-10.2f  Total:₹%-12.2f%s",
            ConsoleUI.DIM + timestamp + ConsoleUI.RESET,
            typeColor + " " + type + " " + ConsoleUI.RESET,
            ConsoleUI.RESET,
            ConsoleUI.BOLD, symbol, ConsoleUI.RESET,
            quantity, pricePerShare, totalAmount,
            pnlStr);
    }
}