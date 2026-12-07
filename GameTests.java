import java.io.File;
import java.io.PrintWriter;
// Payload pursuit - test class
// A small set of tests aimed at the logic most likely to go wrong:
// Card values, the deck, Ace optimisation, scoring, player stats and file saving.


public class GameTests {
    private static int passed = 0;
    private static int failed = 0;
    private static final ScoreCalculator CALC = new ScoreCalculator();
 // Test helpers
   private static void check(String name, boolean condition) {
       if (condition){
           System.out.println("Test " + name + " passed");
           passed++;
       } else {
           System.out.println("Test " + name + " failed");
           failed++;
       }
   }
private static void checkEquals(String name, int expected, int actual){
       if (expected == actual){
              System.out.println("Test " + name + " passed");
              passed++;
         } else {
              System.out.println("Test " + name + " failed: expected " + expected + ", got " + actual);
              failed++;
       }
}

private static void checkThrows(String name,Class<? extends Exception> type, Runnable action){
       try {
           action.run();
           System.out.println("Test " + name + " failed: expected exception " + type.getName());
           failed++;
       } catch (Exception e) {
           if (type.isInstance(e)){
               System.out.println("Test " + name + " passed");
               passed++;
           } else {
               System.out.println("Test " + name + " failed: expected exception " + type.getName() + ", got " + e.getClass().getName() + ")");
               failed++;

           }
       }
   }
   // Builds a hand from ranks.
    private static Hand hand(String... ranks){
       Hand h = new Hand();
       for (String r : ranks) {
              h.addCard(new Card("Spades", r));
       }
       return h;
    }
   private static boolean isVariantA(){
       return RuleConfig.INITIAL_TARGET == 38
               && RuleConfig.OVERSHOOT_MULTIPLIER == 3
                && RuleConfig.PERFECT_HIT_BONUS == -4;
   }
   //------- Card ---------
   private static void testCard() {
       System.out.println("\n--- Card ---");
       checkEquals("number card is worth its face value", 7, new Card("Hearts", "7").getValue());
       checkEquals("10, J, Q, K are each worth 10",
               40, new Card("Hearts", "10").getValue() + new Card("Hearts", "J").getValue()
                       + new Card("Hearts", "Q").getValue() + new Card("Hearts", "K").getValue());
       checkEquals("Ace is worth 11 by default", 11, new Card("Hearts", "A").getValue());
       checkThrows("invalid rank is rejected", IllegalArgumentException.class,
               () -> new Card("Hearts", "1").getValue());
   }
    // ---------- Deck ----------
    private static boolean allUnique(Deck deck) {
        Card[] drawn = new Card[52];
        for (int i = 0; i < 52; i++) {
            drawn[i] = deck.drawCard();
        }
        for (int i = 0; i < 52; i++) {
            for (int j = i + 1; j < 52; j++) {
                if (drawn[i].toString().equals(drawn[j].toString())) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void testDeck() {
        System.out.println("\n--- Deck ---");
        checkEquals("new deck has 52 cards", 52, new Deck().cardsRemaining());

        Deck shuffled = new Deck();
        shuffled.shuffle();
        check("shuffled deck still has 52 unique cards", allUnique(shuffled));

        Deck partlyDrawn = new Deck();
        for (int i = 0; i < 5; i++) partlyDrawn.drawCard();
        partlyDrawn.shuffle();
        checkEquals("shuffle resets the draw position", 52, partlyDrawn.cardsRemaining());

        Deck empty = new Deck();
        for (int i = 0; i < 52; i++) empty.drawCard();
        checkThrows("drawing from an empty deck throws", IllegalStateException.class,
                () -> empty.drawCard());
    }

    // ---------- Hand ----------
    private static void testHand() {
        System.out.println("\n--- Hand ---");
        checkEquals("total adds card values", 39, hand("5", "10", "Q", "3", "A").getTotal());
        checkEquals("counts Aces", 2, hand("A", "5", "A").countAces());

        Hand full = new Hand();
        for (int i = 0; i < 52; i++) full.addCard(new Card("Spades", "2"));
        checkThrows("53rd card is rejected (hand full)", IllegalStateException.class,
                () -> full.addCard(new Card("Spades", "2")));
    }

    // ---------- Ace optimisation ----------
    private static void testAceOptimisation() {
        System.out.println("\n--- Ace optimisation ---");
        // Spec p.20, Jo44 round 1: 39 vs 29 -> keep the Ace at 11
        checkEquals("39 with Ace stays 39 (target 38)", 39, hand("5", "10", "Q", "3", "A").getBestTotal(38));
        // Spec p.20, Sam89 round 1: 43 and 33 are equally close, but 33 scores far better
        checkEquals("43 with Ace drops to 33 (target 38)", 33, hand("6", "9", "7", "A", "8", "2").getBestTotal(38));
        // Spec round 2, Jo44: 36 vs 26 -> keep 36
        checkEquals("36 with Ace stays 36 (target 38)", 36, hand("3", "A", "K", "2", "K").getBestTotal(38));
        // 44 -> 34 is an exact hit on target 34
        checkEquals("44 with Ace drops to 34 (target 34)", 34, hand("K", "K", "4", "A", "9").getBestTotal(34));
        // Two Aces: 22 -> 12 hits the target exactly
        checkEquals("A,A with target 12 gives 12", 12, hand("A", "A").getBestTotal(12));


        // Only valid for Variant A's multiplier.
        if (isVariantA()) {
            checkEquals("41 with Ace drops to 31 (Variant A)", 31,
                    hand("5", "6", "8", "A", "4", "7").getBestTotal(38));
        } else {
            System.out.println("SKIP  Variant-A-only Ace case");
        }

        // Property test: the chosen total must always give the minimum possible score
        boolean allOptimal = true;
        for (int trial = 0; trial < 3000; trial++) {
            Deck deck = new Deck();
            deck.shuffle();
            Hand h = new Hand();
            int n = 1 + (int) (Math.random() * 8);
            for (int i = 0; i < n; i++) h.addCard(deck.drawCard());
            int target = 20 + (int) (Math.random() * 30);

            int raw = h.getTotal();
            int min = Integer.MAX_VALUE;
            for (int k = 0; k <= h.countAces(); k++) {
                min = Math.min(min, ScoreCalculator.scoreForTotal(raw - 10 * k, target));
            }
            if (ScoreCalculator.scoreForTotal(h.getBestTotal(target), target) != min) {
                allOptimal = false;
            }
        }
        check("3000 random hands: best total always gives the minimum score", allOptimal);
    }

    // ---------- Scoring ----------
    private static void testScoring() {
        System.out.println("\n--- Scoring ---");
        int m = RuleConfig.OVERSHOOT_MULTIPLIER;
        int bonus = RuleConfig.PERFECT_HIT_BONUS;

        checkEquals("undershoot by 2 scores 2", 2, ScoreCalculator.scoreForTotal(36, 38));
        checkEquals("overshoot by 5 scores 5 x multiplier", 5 * m, ScoreCalculator.scoreForTotal(43, 38));
        checkEquals("exact hit scores the perfect hit bonus", bonus, ScoreCalculator.scoreForTotal(38, 38));

        // Whole-hand scoring, including Ace optimisation
        checkEquals("Sam89 round 1: 43 -> 33, score 5", 5, CALC.calculateScore(hand("6", "9", "7", "A", "8", "2"), 38));
        checkEquals("perfect hit via Ace (44 -> 34)", bonus, CALC.calculateScore(hand("K", "K", "4", "A", "9"), 34));
    }

    // ---------- Player ----------
    private static void testPlayer() {
        System.out.println("\n--- Player ---");
        Player p = new Player("Jo44");
        check("no matches played: win % is 0 (no divide by zero)", p.getWinPercentage() == 0);

        p.recordMatch(true);
        p.recordMatch(false);
        check("1 win from 2 matches is 50%", p.getWinPercentage() == 50.0);

        p.addScore(5);
        p.resetMatchScore();
        checkEquals("resetMatchScore clears the score but keeps wins", 1, p.getWins() + p.getTotalScore());

        checkThrows("restoring more wins than matches is rejected", IllegalArgumentException.class,
                () -> new Player("X", 1, 2));
    }

    // ---------- Level 7: saving and loading ----------
    private static void testPersistence() throws Exception {
        System.out.println("\n--- Saving and loading (DataStore) ---");
        String pf = "test_players.txt";
        String mf = "test_matches.txt";

        // Round trip: save, then load into fresh arrays
        Player[] saved = new Player[2];
        saved[0] = new Player("Jo44", 4, 2);
        saved[1] = new Player("Sam89", 4, 1);
        DataStore.savePlayers(pf, saved, 2);
        Player[] loaded = new Player[10];
        checkEquals("2 players loaded after saving", 2, DataStore.loadPlayers(pf, loaded));
        checkEquals("player's wins restored", 2, loaded[0].getWins());

        MatchResult[] savedMatches = new MatchResult[1];
        savedMatches[0] = new MatchResult("BotPlayer1", "BotPlayer2", 9, 12, true);
        DataStore.saveMatches(mf, savedMatches, 1);
        MatchResult[] loadedMatches = new MatchResult[10];
        checkEquals("1 match loaded after saving", 1, DataStore.loadMatches(mf, loadedMatches));
        check("match scores and simulated flag restored",
                loadedMatches[0].getScore1() == 9 && loadedMatches[0].getScore2() == 12
                        && loadedMatches[0].isSimulated());

        // A missing file means "no saved data yet", not an error
        checkEquals("missing file loads 0 players", 0, DataStore.loadPlayers("no_such_file.txt", new Player[5]));

        // Corrupt or impossible lines are skipped; only valid ones load
        try (PrintWriter out = new PrintWriter(pf)) {
            out.println("Jo44|4|2");       // valid
            out.println("garbage");        // wrong number of fields
            out.println("Sam|x|1");        // not a number
            out.println("Lee|3|9");        // more wins than matches
            out.println("jo44|1|0");       // duplicate name (ignoring case)
            out.println("Amy|2|1");        // valid
        }
        Player[] messy = new Player[10];
        checkEquals("corrupt lines skipped (2 valid of 6)", 2, DataStore.loadPlayers(pf, messy));

        new File(pf).delete();
        new File(mf).delete();
    }

    public static void main(String[] args) throws Exception {
        testCard();
        testDeck();
        testHand();
        testAceOptimisation();
        testScoring();
        testPlayer();
        testPersistence();

        System.out.println("\n==============================");
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        System.out.println("==============================");
        if (failed > 0) {
            System.exit(1);
        }
    }
}

