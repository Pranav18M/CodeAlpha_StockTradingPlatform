// Market.java
// Manages all stocks and provides rich market analytics

import java.util.*;

public class Market {

    private List<Stock> stocks;
    private Random random;
    private int updateCount;

    public Market() {
        stocks = new ArrayList<>();
        random = new Random();
        updateCount = 0;
        loadStocks();
    }

    private void loadStocks() {
        stocks.add(new Stock("RELIANCE",    "Reliance Industries Ltd",      "Energy",         2850.50));
        stocks.add(new Stock("ONGC",        "Oil & Natural Gas Corp",       "Energy",          278.40));
        stocks.add(new Stock("TCS",         "Tata Consultancy Services",    "Technology",     3920.75));
        stocks.add(new Stock("INFY",        "Infosys Ltd",                  "Technology",     1540.20));
        stocks.add(new Stock("WIPRO",       "Wipro Ltd",                    "Technology",      478.35));
        stocks.add(new Stock("HCLTECH",     "HCL Technologies Ltd",         "Technology",     1285.00));
        stocks.add(new Stock("HDFC",        "HDFC Bank Ltd",                "Finance",        1680.90));
        stocks.add(new Stock("SBIN",        "State Bank of India",          "Finance",         625.60));
        stocks.add(new Stock("BAJFINANCE",  "Bajaj Finance Ltd",            "Finance",        7120.80));
        stocks.add(new Stock("ICICIBANK",   "ICICI Bank Ltd",               "Finance",        1105.30));
        stocks.add(new Stock("TATAMOTORS",  "Tata Motors Ltd",              "Auto",            895.40));
        stocks.add(new Stock("MARUTI",      "Maruti Suzuki India Ltd",      "Auto",          12450.00));
        stocks.add(new Stock("ADANIPORTS",  "Adani Ports & SEZ Ltd",        "Infrastructure", 1340.25));
        stocks.add(new Stock("SUNPHARMA",   "Sun Pharmaceutical Ind",       "Pharma",         1620.70));
        stocks.add(new Stock("DRREDDY",     "Dr. Reddy's Laboratories",     "Pharma",         6850.00));
    }

    public void updatePrices() {
        updateCount++;
        System.out.println();
        ConsoleUI.sectionHeader("Market Update #" + updateCount + " — Live Tick");
        System.out.println();

        double marketSentiment = (random.nextDouble() - 0.48) * 2;

        for (Stock stock : stocks) {
            double stockMove = (random.nextDouble() - 0.5) * 4;
            double totalMove = (stockMove + marketSentiment) / 2;
            double newPrice = stock.getPrice() * (1 + totalMove / 100);
            if (newPrice < 10) newPrice = 10;
            stock.setPrice(newPrice);

            double change = stock.getChange();
            String arrow = change >= 0 ? ConsoleUI.BRIGHT_GREEN + "▲" : ConsoleUI.BRIGHT_RED + "▼";
            String pctStr = String.format("%.2f%%", Math.abs(stock.getChangePercent()));

            System.out.printf("  %-12s %s %s%-8s%s  %s₹%-10.2f%s  %s\n",
                stock.getSymbol(),
                arrow,
                change >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED,
                pctStr,
                ConsoleUI.RESET,
                ConsoleUI.BRIGHT_WHITE,
                stock.getPrice(),
                ConsoleUI.RESET,
                stock.getSparkline()
            );
        }
        System.out.println();
    }

    public void displayMarket() {
        ConsoleUI.sectionHeader("Live Market — NSE India");

        System.out.printf("  %s%-12s %-30s %-10s %-16s %-20s %-10s%s\n",
            ConsoleUI.BOLD + ConsoleUI.BRIGHT_CYAN,
            "SYMBOL", "COMPANY", "SECTOR", "PRICE (₹)", "CHANGE", "TREND",
            ConsoleUI.RESET);
        ConsoleUI.thinSeparator(ConsoleUI.DIM);

        String lastSector = "";
        for (Stock stock : stocks) {
            if (!stock.getSector().equals(lastSector)) {
                System.out.printf("  %s  ── %s ──%s\n",
                    ConsoleUI.DIM, stock.getSector().toUpperCase(), ConsoleUI.RESET);
                lastSector = stock.getSector();
            }

            double change = stock.getChange();
            String priceColor = change >= 0 ? ConsoleUI.BRIGHT_GREEN : ConsoleUI.BRIGHT_RED;
            String changeStr = ConsoleUI.formatChange(change, stock.getChangePercent());

            System.out.printf("  %-12s %s%-30s%s %s%-10s%s %s%-16s%s %-20s %s\n",
                ConsoleUI.BOLD + stock.getSymbol() + ConsoleUI.RESET,
                ConsoleUI.DIM, stock.getCompanyName(), ConsoleUI.RESET,
                ConsoleUI.DIM, stock.getSector(), ConsoleUI.RESET,
                priceColor, String.format("₹%-10.2f", stock.getPrice()), ConsoleUI.RESET,
                changeStr,
                stock.getSparkline()
            );
        }

        ConsoleUI.thinSeparator(ConsoleUI.DIM);
        displayMarketSummary();
    }

    private void displayMarketSummary() {
        List<Stock> sorted = new ArrayList<>(stocks);
        sorted.sort((a, b) -> Double.compare(b.getChangePercent(), a.getChangePercent()));

        System.out.println();
        System.out.printf("  %s TOP GAINERS%s                          %s TOP LOSERS%s\n",
            ConsoleUI.BOLD + ConsoleUI.BRIGHT_GREEN, ConsoleUI.RESET,
            ConsoleUI.BOLD + ConsoleUI.BRIGHT_RED, ConsoleUI.RESET);

        int count = Math.min(3, sorted.size());
        for (int i = 0; i < count; i++) {
            Stock gainer = sorted.get(i);
            Stock loser  = sorted.get(sorted.size() - 1 - i);
            System.out.printf("  %s%-12s %+.2f%%%s    %s%-12s %+.2f%%%s\n",
                ConsoleUI.BRIGHT_GREEN, gainer.getSymbol(), gainer.getChangePercent(), ConsoleUI.RESET,
                ConsoleUI.BRIGHT_RED,   loser.getSymbol(),  loser.getChangePercent(),  ConsoleUI.RESET);
        }
        System.out.println();
    }

    public Stock findStock(String symbol) {
        return stocks.stream()
            .filter(s -> s.getSymbol().equalsIgnoreCase(symbol))
            .findFirst()
            .orElse(null);
    }

    public List<Stock> getStocks() { return stocks; }
    public int getUpdateCount()    { return updateCount; }
}