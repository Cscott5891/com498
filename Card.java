// Card - signle playing card.
// In payload pursuit the suit is irrelevant to scoring.
// Fields are set once in the constructors and never changed.
public class Card {

    private String suit; // Hearts, Diamonds, clubs or suits
    private String rank; // 2, 10, J, Q, K or A

    // Creates a card with the given suit and rank.
    public Card(String suit, String rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public String getSuit() {
        return suit;
    }

    public String getRank() {
        return rank;
    }

    public int getValue() {
        switch (rank) {
            case "2":
                return 2;
            case "3":
                return 3;
            case "4":
                return 4;
            case "5":
                return 5;
            case "6":
                return 6;
            case "7":
                return 7;
            case "8":
                return 8;
            case "9":
                return 9;
            case "J":
                return 10;
            case "10":
                return 10;
            case "Q":
                return 10;
            case "K":
                return 10;
            case "A":
                return 11;
            default:
                throw new IllegalArgumentException("Invalid rank: " + rank);
        }
    }
// Display form used when cards are printed.
    public String toString() {
        return rank + " of " + suit;
    }

}
