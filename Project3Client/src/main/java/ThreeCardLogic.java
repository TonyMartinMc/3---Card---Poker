import java.util.ArrayList;
import java.util.Collections;

/**
 * ThreeCardLogic contains all the static methods needed to evaluate
 * three card poker hands, calculate payouts, and compare hands.
 * 
 * This class will be tested with JUnit 5 tests.
 */
public class ThreeCardLogic {
    
    // Hand rank constants (lower number = better hand)
    public static final int STRAIGHT_FLUSH = 1;
    public static final int THREE_OF_A_KIND = 2;
    public static final int STRAIGHT = 3;
    public static final int FLUSH = 4;
    public static final int PAIR = 5;
    public static final int HIGH_CARD = 0;
    
    /**
     * Evaluates a three-card poker hand and returns its rank.
     * 
     * @param hand ArrayList of 3 Card objects
     * @return int representing hand rank (1=Straight Flush, 2=Three of a Kind, 
     *         3=Straight, 4=Flush, 5=Pair, 0=High Card)
     */
    public static int evalHand(ArrayList<Card> hand) {
        if (hand == null || hand.size() != 3) {
            return HIGH_CARD;
        }
        
        if (isStraightFlush(hand)) {
            return STRAIGHT_FLUSH;
        }
        if (isThreeOfAKind(hand)) {
            return THREE_OF_A_KIND;
        }
        if (isStraight(hand)) {
            return STRAIGHT;
        }
        if (isFlush(hand)) {
            return FLUSH;
        }
        if (isPair(hand)) {
            return PAIR;
        }
        
        return HIGH_CARD;
    }
    
    /**
     * Calculates the Pair Plus winnings based on hand rank.
     * Payouts: Straight Flush 40:1, Three of a Kind 30:1, Straight 6:1, 
     *          Flush 3:1, Pair 1:1, High Card loses bet
     * 
     * @param hand ArrayList of 3 Card objects
     * @param bet The Pair Plus wager amount
     * @return int The amount won (0 if hand is less than a pair, which means losing the bet)
     */
    public static int evalPPWinnings(ArrayList<Card> hand, int bet) {
        if (hand == null || hand.size() != 3 || bet <= 0) {
            return 0;
        }
        
        int handRank = evalHand(hand);
        
        switch(handRank) {
            case STRAIGHT_FLUSH:
                return bet * 40;
            case THREE_OF_A_KIND:
                return bet * 30;
            case STRAIGHT:
                return bet * 6;
            case FLUSH:
                return bet * 3;
            case PAIR:
                return bet * 1;
            default:  // HIGH_CARD loses the bet
                return 0;
        }
    }
    
    /**
     * Compares the dealer's hand to the player's hand.
     * Returns 2 if player wins, 1 if dealer wins, 0 if tie.
     * 
     * @param dealer ArrayList of 3 Card objects (dealer's hand)
     * @param player ArrayList of 3 Card objects (player's hand)
     * @return int 2=player wins, 1=dealer wins, 0=tie
     */
    public static int compareHands(ArrayList<Card> dealer, ArrayList<Card> player) {
        if (dealer == null || player == null || dealer.size() != 3 || player.size() != 3) {
            return 0;
        }
        
        int dealerRank = evalHand(dealer);
        int playerRank = evalHand(player);
        
        // Lower rank number is better (1=Straight Flush is best)
        if (playerRank < dealerRank) {
            return 2;  // Player wins
        } else if (dealerRank < playerRank) {
            return 1;  // Dealer wins
        } else {
            // Same hand rank, compare high cards
            int dealerHigh = getHighCard(dealer);
            int playerHigh = getHighCard(player);
            
            if (playerHigh > dealerHigh) {
                return 2;  // Player wins
            } else if (dealerHigh > playerHigh) {
                return 1;  // Dealer wins
            } else {
                return 0;  // Tie (rare in 3-card poker)
            }
        }
    }
    
    /**
     * Checks if the dealer's hand qualifies (Queen high or better).
     * 
     * @param hand ArrayList of 3 Card objects
     * @return boolean true if dealer has at least Queen high
     */
    public static boolean isQueenHighOrBetter(ArrayList<Card> hand) {
        if (hand == null || hand.size() != 3) {
            return false;
        }
        
        // If dealer has any pair or better, they qualify
        int handRank = evalHand(hand);
        if (handRank != HIGH_CARD) {
            return true;
        }
        
        // For high card hands, check if highest card is Queen (12) or better
        int highCard = getHighCard(hand);
        return highCard >= 12;  // 12=Queen, 13=King, 14=Ace
    }
    
    /**
     * Helper method: Checks if hand is a straight flush.
     */
    private static boolean isStraightFlush(ArrayList<Card> hand) {
        return isStraight(hand) && isFlush(hand);
    }
    
    /**
     * Helper method: Checks if hand is three of a kind.
     */
    private static boolean isThreeOfAKind(ArrayList<Card> hand) {
        int val1 = hand.get(0).getValue();
        int val2 = hand.get(1).getValue();
        int val3 = hand.get(2).getValue();
        
        return (val1 == val2 && val2 == val3);
    }
    
    /**
     * Helper method: Checks if hand is a straight.
     */
    private static boolean isStraight(ArrayList<Card> hand) {
        ArrayList<Integer> values = new ArrayList<>();
        values.add(hand.get(0).getValue());
        values.add(hand.get(1).getValue());
        values.add(hand.get(2).getValue());
        Collections.sort(values);
        
        // Check for consecutive values
        if (values.get(1) == values.get(0) + 1 && values.get(2) == values.get(1) + 1) {
            return true;
        }
        
        // Special case: Ace-2-3 straight (Ace can be low)
        if (values.get(0) == 2 && values.get(1) == 3 && values.get(2) == 14) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Helper method: Checks if hand is a flush.
     */
    private static boolean isFlush(ArrayList<Card> hand) {
        char suit1 = hand.get(0).getSuit();
        char suit2 = hand.get(1).getSuit();
        char suit3 = hand.get(2).getSuit();
        
        return (suit1 == suit2 && suit2 == suit3);
    }
    
    /**
     * Helper method: Checks if hand contains a pair.
     */
    private static boolean isPair(ArrayList<Card> hand) {
        int val1 = hand.get(0).getValue();
        int val2 = hand.get(1).getValue();
        int val3 = hand.get(2).getValue();
        
        return (val1 == val2 || val2 == val3 || val1 == val3);
    }
    
    /**
     * Helper method: Gets the highest card value in the hand.
     */
    private static int getHighCard(ArrayList<Card> hand) {
        int maxValue = 0;
        for (Card card : hand) {
            if (card.getValue() > maxValue) {
                maxValue = card.getValue();
            }
        }
        return maxValue;
    }
}
