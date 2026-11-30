// ScoreCalculator - turns a hand and the current target into a round score. Lower scores are better.

public class ScoreCalculator {
// Scores a hand using its Ace-optimized best total against the target.
    public int calculateScore(Hand hand, int target) {

        int total = hand.getBestTotal(target);
        int difference = Math.abs(target - total);

        if (difference == 0) {
            return RuleConfig.PERFECT_HIT_BONUS; // Perfect hit bonus
        } else if (total > target) {
            return difference * RuleConfig.OVERSHOOT_MULTIPLIER; // Overshoot penalty
        } else {
            return difference; // Undershoot penalty
        }
    }

}