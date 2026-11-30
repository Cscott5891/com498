// Hand - the cards one player holds in the current round.
// Stored in a fixed arrary of 52 cards.
// "Cardcount" keeps track of how many cards are currently in the hand.
// Hand knows card TOTALS and Ace optimization for scoring purposes.
public class Hand {
    private Card[] cards; // the cards held.
    private int cardCount; // number of cards currently in the hand.

    // Creates an empty hand with a capacity for 52 cards.
    public Hand() {
        cards = new Card[52];
        cardCount = 0;
    }
    // Adds a card to the hand. Throws an exception if the hand is full.
    public void addCard(Card card) {
        if (cardCount < cards.length) {
            cards[cardCount++] = card;
        } else {
            throw new IllegalStateException("Hand is full.");
        }
    }
// Sum of all card values with every Ace countated as 11.
    public int getTotal() {
        int totalValue = 0;
        for (int i = 0; i < cardCount; i++) {
            totalValue += cards[i].getValue();
        }
        return totalValue;
    }
    // Number of Aces in the hand.
    public int countAces() {
        int aceCount = 0;
        for (int i = 0; i < cardCount; i++) {
            if (cards[i].getRank().equals("A")) {
                aceCount++;
            }
        }
        return aceCount;
    }
    // Ace optimization, starts with every ace coutned as 11, then tries counting 0, 1.
    // Ace as 1 and keeps whichever.
    // Total gives the LOWEST round score against the target.
    public int getBestTotal(int target) {

        int totalValue = getTotal();
        int aceCount = countAces();

        int bestTotal = totalValue;
        int bestDistance = Math.abs(target - totalValue);

        for (int i = 0; i < aceCount; i++) {

            // Change one Ace from 11 to 1.
            totalValue -= 10;
            int distance = Math.abs(target - totalValue);
            // Strict "<": on an exact tie we keep the earlier total.

            if (distance < bestDistance) {
                bestDistance = distance;
                bestTotal = totalValue;
            }
        }

        return bestTotal;
    }
}

