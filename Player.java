// Player - one player and their running statistics.
// Two kinds of data are kept here:
// - per-match state which reset at the start of each match/round.
// - lifetime static which persist for the whole program run.
public class Player {
    private String name;
    private Hand hand; // cards held in the current round
    private int totalScore; // cumulative score in the current
    private int matchesPlayed; // lifetime matches played
    private int wins; // lifetime match wins

    // Creates a new player with an empty hand and zeroed statistics.
    public Player(String name) {
        this.name = name;
        this.hand = new Hand();
        this.totalScore = 0;
        this.matchesPlayed = 0;
        this.wins = 0;
    }
    public Player(String name, int matchesPlayed, int wins){
        this(name);
        if (matchesPlayed < 0 || wins < 0 || wins > matchesPlayed) {
            throw new IllegalArgumentException("Invalid matches played or wins");
        }
        this.matchesPlayed = matchesPlayed;
        this.wins = wins;
    }

    public String getName() {
        return name;
    }

    public Hand getHand() {
        return hand;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getMatchesPlayed() {
        return matchesPlayed;
    }

    public int getWins() {
        return wins;
    }

    public void addScore(int score) {
        totalScore += score;
    }

    public void resetHand() {
        hand = new Hand();
    }

    public void resetMatchScore() {
        totalScore = 0;
    }

    public void recordMatch(boolean won) {
        matchesPlayed++;
        if (won) {
            wins++;
        }
    }

    public double getWinPercentage() {
        if (matchesPlayed == 0) {
            return 0;
        }
        return 100.0 * wins / matchesPlayed;
    }
}