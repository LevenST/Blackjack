package practice;

/**
 * Minimal ANSI color helpers for terminal output.
 * Can be disabled by setting -DnoColor=true.
 */
public final class Ansi {
    private static final boolean ENABLED = !Boolean.getBoolean("noColor");

    public static final String RESET = ENABLED ? "\u001B[0m" : "";
    public static final String BOLD = ENABLED ? "\u001B[1m" : "";
    public static final String DIM = ENABLED ? "\u001B[2m" : "";

    public static final String BLACK = ENABLED ? "\u001B[30m" : "";
    public static final String RED = ENABLED ? "\u001B[31m" : "";
    public static final String GREEN = ENABLED ? "\u001B[32m" : "";
    public static final String YELLOW = ENABLED ? "\u001B[33m" : "";
    public static final String BLUE = ENABLED ? "\u001B[34m" : "";
    public static final String MAGENTA = ENABLED ? "\u001B[35m" : "";
    public static final String CYAN = ENABLED ? "\u001B[36m" : "";
    public static final String GRAY = ENABLED ? "\u001B[90m" : "";

    private Ansi() {}

    public static String wrap(String color, String text) {
        if (!ENABLED) return text;
        return color + text + RESET;
    }
}

