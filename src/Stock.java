// Stock.java
// Represents a single stock — with price history and change tracking

import java.util.ArrayList;
import java.util.List;

public class Stock {

    private String symbol;
    private String companyName;
    private String sector;
    private double price;
    private double previousPrice;
    private double openingPrice;
    private List<Double> priceHistory;

    public Stock(String symbol, String companyName, String sector, double price) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.sector = sector;
        this.price = price;
        this.previousPrice = price;
        this.openingPrice = price;
        this.priceHistory = new ArrayList<>();
        this.priceHistory.add(price);
    }

    public void setPrice(double newPrice) {
        this.previousPrice = this.price;
        this.price = Math.round(newPrice * 100.0) / 100.0;
        this.priceHistory.add(this.price);
        if (priceHistory.size() > 20) {
            priceHistory.remove(0);
        }
    }

    public double getChange() {
        return price - previousPrice;
    }

    public double getChangePercent() {
        if (previousPrice == 0) return 0;
        return ((price - previousPrice) / previousPrice) * 100;
    }

    public double getDayChangePercent() {
        if (openingPrice == 0) return 0;
        return ((price - openingPrice) / openingPrice) * 100;
    }

    public String getSparkline() {
        if (priceHistory.size() < 2) return "  ——  ";
        double min = priceHistory.stream().mapToDouble(d -> d).min().orElse(0);
        double max = priceHistory.stream().mapToDouble(d -> d).max().orElse(1);
        String[] bars = {"▁", "▂", "▃", "▄", "▅", "▆", "▇", "█"};
        StringBuilder spark = new StringBuilder();
        int show = Math.min(priceHistory.size(), 8);
        List<Double> recent = priceHistory.subList(priceHistory.size() - show, priceHistory.size());
        for (double p : recent) {
            int idx = (max == min) ? 3 : (int) ((p - min) / (max - min) * 7);
            spark.append(bars[Math.min(idx, 7)]);
        }
        return spark.toString();
    }

    public String getSymbol()           { return symbol; }
    public String getCompanyName()      { return companyName; }
    public String getSector()           { return sector; }
    public double getPrice()            { return price; }
    public double getPreviousPrice()    { return previousPrice; }
    public List<Double> getPriceHistory(){ return priceHistory; }
}