// ASSIGNED VARIANT: Variant A
// Rounds 5 | Initial target 38 | Overshoot x3 | Perfect hit -4 | Target shift +/-4
// Simulation: first player guesses 2-6 cards, second player guesses first + 1
// All of these values live in RuleConfig.java, not scattered through the code.

//Main - program entry point, It just creates a game and starts the menu loop; all logic lives in the other classes.
public class Main {
    public static void main(String[] args) {
        new Game().menu();
    }
}
