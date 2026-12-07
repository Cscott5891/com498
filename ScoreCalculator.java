// ScoreCalculator - turns a hand and the current target into a round score. Lower scores are better.

public class ScoreCalculator {

    public int calculateScore(Hand hand, int target) {
        return scoreForTotal(hand.getBestTotal(target), target);
    }

    public static int scoreForTotal(int total, int target) {
        int difference = Math.abs(target - total);

        if (difference == 0) {
            return RuleConfig.PERFECT_HIT_BONUS;
        } else if (total > target) {
            return difference * RuleConfig.OVERSHOOT_MULTIPLIER;
        } else {
            return difference;
        }
    }
}