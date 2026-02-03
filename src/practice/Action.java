package practice;

public enum Action {
    HIT("h"),
    STAND("s"),
    DOUBLE("d"),
    SPLIT("p"),
    SHOW_COUNT("c"),
    QUIT("q");

    private final String key;

    Action(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }

    public static Action fromInput(String s) {
        if (s == null) return null;
        String t = s.trim().toLowerCase();
        if (t.isEmpty()) return null;
        for (Action a : values()) {
            if (a.key.equals(t)) return a;
        }
        return null;
    }
}

