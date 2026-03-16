// ConsoleUI.java
// Handles all the visual output — colors, borders, animations, formatting
// This is what makes the platform look impressive in the terminal

public class ConsoleUI {

    // ANSI color codes — makes the terminal come alive
    public static final String RESET   = "\u001B[0m";
    public static final String BOLD    = "\u001B[1m";
    public static final String DIM     = "\u001B[2m";

    // Foreground colors
    public static final String BLACK   = "\u001B[30m";
    public static final String RED     = "\u001B[31m";
    public static final String GREEN   = "\u001B[32m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String BLUE    = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN    = "\u001B[36m";
    public static final String WHITE   = "\u001B[37m";

    // Bright variants
    public static final String BRIGHT_RED    = "\u001B[91m";
    public static final String BRIGHT_GREEN  = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_BLUE   = "\u001B[94m";
    public static final String BRIGHT_CYAN   = "\u001B[96m";
    public static final String BRIGHT_WHITE  = "\u001B[97m";

    // Background colors
    public static final String BG_BLACK  = "\u001B[40m";
    public static final String BG_RED    = "\u001B[41m";
    public static final String BG_GREEN  = "\u001B[42m";
    public static final String BG_BLUE   = "\u001B[44m";
    public static final String BG_CYAN   = "\u001B[46m";

    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void typeWriter(String text, int delayMs) {
        for (char c : text.toCharArray()) {
            System.out.print(c);
            System.out.flush();
            try { Thread.sleep(delayMs); } catch (InterruptedException ignored) {}
        }
        System.out.println();
    }

    public static void loadingBar(String label, int steps, int delayMs) {
        System.out.print("  " + CYAN + label + " [" + RESET);
        for (int i = 0; i < steps; i++) {
            System.out.print(BRIGHT_GREEN + "█" + RESET);
            System.out.flush();
            try { Thread.sleep(delayMs); } catch (InterruptedException ignored) {}
        }
        System.out.println(CYAN + "] " + BRIGHT_GREEN + "DONE" + RESET);
    }

    public static void separator(String color) {
        System.out.println(color + "  ═══════════════════════════════════════════════════════════════════" + RESET);
    }

    public static void thinSeparator(String color) {
        System.out.println(color + "  ───────────────────────────────────────────────────────────────────" + RESET);
    }

    public static String formatChange(double change, double pct) {
        if (change > 0) {
            return BRIGHT_GREEN + String.format("+%.2f (+%.2f%%)", change, pct) + RESET;
        } else if (change < 0) {
            return BRIGHT_RED + String.format("%.2f (%.2f%%)", change, pct) + RESET;
        } else {
            return DIM + "0.00 (0.00%)" + RESET;
        }
    }

    public static String colorValue(double value, String format) {
        String formatted = String.format(format, value);
        if (value > 0) return BRIGHT_GREEN + "+" + formatted + RESET;
        if (value < 0) return BRIGHT_RED + formatted + RESET;
        return DIM + formatted + RESET;
    }

    public static String trendArrow(double change) {
        if (change > 0)  return BRIGHT_GREEN + " ▲ " + RESET;
        if (change < 0)  return BRIGHT_RED   + " ▼ " + RESET;
        return DIM + " ● " + RESET;
    }

    public static String badge(String text, String bg, String fg) {
        return bg + fg + BOLD + " " + text + " " + RESET;
    }

    public static void sectionHeader(String title) {
        System.out.println();
        separator(CYAN);
        System.out.println("  " + BOLD + BRIGHT_CYAN + "  ◆  " + title.toUpperCase() + RESET);
        separator(CYAN);
    }

    public static String center(String text, int width) {
        int padding = (width - text.length()) / 2;
        return " ".repeat(Math.max(0, padding)) + text;
    }

    public static void infoRow(String label, String value, String valueColor) {
        System.out.printf("  " + DIM + "%-26s" + RESET + valueColor + "%s" + RESET + "\n", label, value);
    }
}