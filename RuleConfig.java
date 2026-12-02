public final class RuleConfig {
    public static final int INITIAL_TARGET = 38;
    public static final int ROUNDS_PER_MATCH = 5;
    public static final int OVERSHOOT_MULTIPLIER = 3;
    public static final int PERFECT_HIT_BONUS= -4;
    public static final int TARGET_SHIFT = 4;
    public static final int SIM_MIN_CARDS = 2;
    public static final int SIM_MAX_CARDS = 6;
    public static final int SIM_OFFSET = 1;
    public static final int MAX_PLAYERS= 1000;
    public static final int MAX_MATCHES= 10000;

    public static final String PLAYER_FILE = "players.txt";
    public static final String MATCH_FILE = "matches.txt";

    private RuleConfig() {
    }
}
