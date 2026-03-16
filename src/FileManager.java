// FileManager.java
// Saves and loads all user data — balance, holdings, cost basis, transactions, realized P&L

import java.io.*;
import java.util.Map;

public class FileManager {

    private static final String PORTFOLIO_FILE    = "data/portfolio.txt";
    private static final String TRANSACTIONS_FILE = "data/transactions.txt";

    public static void savePortfolio(User user) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(PORTFOLIO_FILE))) {
            w.write("BALANCE:"  + user.getBalance());           w.newLine();
            w.write("STARTING:" + user.getStartingBalance());   w.newLine();
            w.write("REALIZED:" + user.getPortfolio().getTotalRealizedPnL()); w.newLine();

            Map<String, Integer> holdings = user.getPortfolio().getHoldings();
            Map<String, Double>  invested = user.getPortfolio().getTotalInvestedMap();

            for (Map.Entry<String, Integer> e : holdings.entrySet()) {
                String sym  = e.getKey();
                int    qty  = e.getValue();
                double cost = invested.getOrDefault(sym, 0.0);
                w.write(sym + ":" + qty + ":" + cost);
                w.newLine();
            }
        } catch (IOException e) {
            System.out.println(ConsoleUI.BRIGHT_RED + "  Warning: Could not save portfolio." + ConsoleUI.RESET);
        }
    }

    public static void saveTransactions(User user) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(TRANSACTIONS_FILE))) {
            for (Transaction t : user.getTransactionHistory()) {
                w.write(t.toFileString());
                w.newLine();
            }
        } catch (IOException e) {
            System.out.println(ConsoleUI.BRIGHT_RED + "  Warning: Could not save transactions." + ConsoleUI.RESET);
        }
    }

    public static void loadPortfolio(User user) {
        File file = new File(PORTFOLIO_FILE);
        if (!file.exists() || file.length() == 0) return;

        try (BufferedReader r = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (line.startsWith("BALANCE:")) {
                    user.setBalance(Double.parseDouble(line.substring(8)));
                } else if (line.startsWith("STARTING:")) {
                    user.setStartingBalance(Double.parseDouble(line.substring(9)));
                } else if (line.startsWith("REALIZED:")) {
                    user.getPortfolio().setTotalRealizedPnL(Double.parseDouble(line.substring(9)));
                } else {
                    String[] parts = line.split(":");
                    if (parts.length == 3) {
                        String sym  = parts[0];
                        int    qty  = Integer.parseInt(parts[1]);
                        double cost = Double.parseDouble(parts[2]);
                        user.getPortfolio().addStock(sym, qty);
                        user.getPortfolio().getTotalInvestedMap().put(sym, cost);
                    } else if (parts.length == 2) {
                        user.getPortfolio().addStock(parts[0], Integer.parseInt(parts[1]));
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println(ConsoleUI.BRIGHT_RED + "  Warning: Could not load portfolio." + ConsoleUI.RESET);
        }
    }

    public static void loadTransactions(User user) {
        File file = new File(TRANSACTIONS_FILE);
        if (!file.exists() || file.length() == 0) return;

        try (BufferedReader r = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split(",", 6);
                if (p.length >= 5) {
                    String type      = p[0];
                    String symbol    = p[1];
                    int    qty       = Integer.parseInt(p[2]);
                    double price     = Double.parseDouble(p[3]);
                    double realPnL   = Double.parseDouble(p[4]);
                    String timestamp = p.length == 6 ? p[5] : "—";
                    user.addTransaction(new Transaction(type, symbol, qty, price, realPnL, timestamp));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println(ConsoleUI.BRIGHT_RED + "  Warning: Could not load transactions." + ConsoleUI.RESET);
        }
    }
}