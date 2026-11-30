// Deck - a standard 52 - card deck stored in a plain array.
// Drawing does not remove cards from the array. Instead, "nextCard" is an index.
// The cards from nextCard onwards are the ones still "in the deck".
public class Deck {
    private Card[] cards; // all 52 cards
    private int nextCard; // index of the next card to be drawn

    // Builds a new, ORDERED deck.
    public Deck() {
        cards = new Card[52];
        String[] suits = {"Hearts", "Diamonds", "Clubs", "Spades"};
        String[] ranks = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};

        int index = 0;
        for (String suit : suits) {
            for (String rank : ranks) {
                cards[index++] = new Card(suit, rank);
            }
        }
        nextCard = 0;
    }
// prints every card in its current order.
    public void displayDeck() {
        for (Card card : cards) {
            System.out.println(card);
        }
    }
// Deals the next card and moves the draw position on by one. Throws IllegalStateException if all 52 cards have already been drawn.
    public Card drawCard() {
        if (nextCard < cards.length) {
            return cards[nextCard++];
        } else {
            throw new IllegalStateException("No more cards in the deck.");
        }
    }
// How many cards are still available to draw.
    public int cardsRemaining() {
        return cards.length - nextCard;
    }
// Average card value of the cards still in the deck.
    public void shuffle() {
        for (int i = cards.length - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
        nextCard = 0; // Reset nextCard after shuffling
    }
}
