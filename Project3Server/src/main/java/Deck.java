import java.util.ArrayList;
import java.util.Collections;
import java.security.SecureRandom;
import java.util.Random;

/**
 * Represents a standard 52-card deck.
 * Provides methods to create, shuffle, and deal cards.
 */
public class Deck {
    private ArrayList<Card> cards;
    private static final Random random = new SecureRandom();
    
    /**
     * Constructor - creates and initializes a new 52-card deck.
     */
    public Deck() {
        newDeck();
    }
    
    /**
     * Creates a new standard 52-card deck.
     * Clears any existing cards and creates 13 cards of each suit.
     */
    public void newDeck() {
        cards = new ArrayList<>();
        char[] suits = {'H', 'D', 'C', 'S'};
        
        // Create 13 cards for each suit (2 through Ace)
        for (char suit : suits) {
            for (int value = 2; value <= 14; value++) {
                cards.add(new Card(suit, value));
            }
        }
    }
    
    /**
     * Shuffles the deck using Collections.shuffle() with a more robust random number generator.
     * Uses current time in nanoseconds as part of the seed for better randomness.
     */
    public void shuffle() {
        // Use multiple shuffle passes for better randomization
        for (int i = 0; i < 3; i++) {
            Collections.shuffle(cards, random);
        }
        
        // Additional Fisher-Yates shuffle for good measure
        for (int i = cards.size() - 1; i > 0; i--) {
            int index = random.nextInt(i + 1);
            // Simple swap
            Card temp = cards.get(index);
            cards.set(index, cards.get(i));
            cards.set(i, temp);
        }
    }
    
    /**
     * Deals (removes and returns) the top card from the deck.
     * 
     * @return The card dealt from the top of the deck
     * @throws IllegalStateException if the deck is empty
     */
    public Card dealCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Cannot deal from an empty deck");
        }
        return cards.remove(0);
    }
    
    /**
     * Returns the number of cards remaining in the deck.
     * 
     * @return The size of the deck
     */
    public int size() {
        return cards.size();
    }
}
