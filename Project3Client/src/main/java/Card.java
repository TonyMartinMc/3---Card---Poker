import java.io.Serializable;

/**
 * Represents a playing card with a suit and value.
 * This class is Serializable so it can be transmitted over the network
 * between the server and clients in the PokerInfo object.
 */
public class Card implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private char suit;  // 'H' = Hearts, 'D' = Diamonds, 'C' = Clubs, 'S' = Spades
    private int value;  // 2-14 (11=Jack, 12=Queen, 13=King, 14=Ace)
    
    /**
     * Constructor to create a card with specified suit and value.
     * 
     * @param suit The suit of the card ('H', 'D', 'C', or 'S')
     * @param value The value of the card (2-14)
     */
    public Card(char suit, int value) {
        this.suit = suit;
        this.value = value;
    }
    
    /**
     * Gets the suit of the card.
     * 
     * @return The suit character
     */
    public char getSuit() {
        return suit;
    }
    
    /**
     * Gets the value of the card.
     * 
     * @return The card value (2-14)
     */
    public int getValue() {
        return value;
    }
    
    /**
     * Returns a string representation of the card.
     * 
     * @return String in format "Value of Suit" (e.g., "Ace of Spades")
     */
    @Override
    public String toString() {
        String valueStr;
        switch(value) {
            case 11: valueStr = "Jack"; break;
            case 12: valueStr = "Queen"; break;
            case 13: valueStr = "King"; break;
            case 14: valueStr = "Ace"; break;
            default: valueStr = String.valueOf(value);
        }
        
        String suitStr;
        switch(suit) {
            case 'H': suitStr = "Hearts"; break;
            case 'D': suitStr = "Diamonds"; break;
            case 'C': suitStr = "Clubs"; break;
            case 'S': suitStr = "Spades"; break;
            default: suitStr = "Unknown";
        }
        
        return valueStr + " of " + suitStr;
    }
    
    /**
     * Returns a short string representation for display (e.g., "A♠")
     * 
     * @return Short string representation
     */
    public String toShortString() {
        String valueStr;
        switch(value) {
            case 11: valueStr = "J"; break;
            case 12: valueStr = "Q"; break;
            case 13: valueStr = "K"; break;
            case 14: valueStr = "A"; break;
            default: valueStr = String.valueOf(value);
        }
        
        char suitChar;
        switch(suit) {
            case 'H': suitChar = '♥'; break;
            case 'D': suitChar = '♦'; break;
            case 'C': suitChar = '♣'; break;
            case 'S': suitChar = '♠'; break;
            default: suitChar = '?';
        }
        
        return valueStr + suitChar;
    }
}
