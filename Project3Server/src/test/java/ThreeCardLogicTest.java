import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;

/**
 * JUnit 5 tests for the ThreeCardLogic class.
 * Tests all major methods for hand evaluation, comparison, and payout calculation.
 */
public class ThreeCardLogicTest {
    
    private ArrayList<Card> hand;
    
    @BeforeEach
    public void setUp() {
        hand = new ArrayList<>();
    }
    
    // ==================== evalHand Tests ====================
    
    @Test
    public void testEvalHandStraightFlush() {
        // Create a straight flush: 5♥ 6♥ 7♥
        hand.add(new Card('H', 5));
        hand.add(new Card('H', 6));
        hand.add(new Card('H', 7));
        
        assertEquals(ThreeCardLogic.STRAIGHT_FLUSH, ThreeCardLogic.evalHand(hand),
                    "Should recognize straight flush");
    }
    
    @Test
    public void testEvalHandThreeOfAKind() {
        // Create three of a kind: K♠ K♥ K♦
        hand.add(new Card('S', 13));
        hand.add(new Card('H', 13));
        hand.add(new Card('D', 13));
        
        assertEquals(ThreeCardLogic.THREE_OF_A_KIND, ThreeCardLogic.evalHand(hand),
                    "Should recognize three of a kind");
    }
    
    @Test
    public void testEvalHandStraight() {
        // Create a straight: 9♠ 10♥ J♦ (different suits)
        hand.add(new Card('S', 9));
        hand.add(new Card('H', 10));
        hand.add(new Card('D', 11));
        
        assertEquals(ThreeCardLogic.STRAIGHT, ThreeCardLogic.evalHand(hand),
                    "Should recognize straight");
    }
    
    @Test
    public void testEvalHandStraightAceLow() {
        // Create Ace-low straight: A♠ 2♥ 3♦
        hand.add(new Card('S', 14));
        hand.add(new Card('H', 2));
        hand.add(new Card('D', 3));
        
        assertEquals(ThreeCardLogic.STRAIGHT, ThreeCardLogic.evalHand(hand),
                    "Should recognize Ace-low straight");
    }
    
    @Test
    public void testEvalHandFlush() {
        // Create a flush: 2♣ 7♣ K♣ (same suit, not consecutive)
        hand.add(new Card('C', 2));
        hand.add(new Card('C', 7));
        hand.add(new Card('C', 13));
        
        assertEquals(ThreeCardLogic.FLUSH, ThreeCardLogic.evalHand(hand),
                    "Should recognize flush");
    }
    
    @Test
    public void testEvalHandPair() {
        // Create a pair: 8♠ 8♥ 3♦
        hand.add(new Card('S', 8));
        hand.add(new Card('H', 8));
        hand.add(new Card('D', 3));
        
        assertEquals(ThreeCardLogic.PAIR, ThreeCardLogic.evalHand(hand),
                    "Should recognize pair");
    }
    
    @Test
    public void testEvalHandHighCard() {
        // Create high card hand: 2♠ 7♥ K♦ (no pattern)
        hand.add(new Card('S', 2));
        hand.add(new Card('H', 7));
        hand.add(new Card('D', 13));
        
        assertEquals(ThreeCardLogic.HIGH_CARD, ThreeCardLogic.evalHand(hand),
                    "Should recognize high card");
    }
    
    @Test
    public void testEvalHandInvalidSize() {
        // Test with wrong number of cards
        hand.add(new Card('S', 5));
        hand.add(new Card('H', 6));
        
        assertEquals(ThreeCardLogic.HIGH_CARD, ThreeCardLogic.evalHand(hand),
                    "Should return HIGH_CARD for invalid hand size");
    }
    
    @Test
    public void testEvalHandNull() {
        // Test with null hand
        assertEquals(ThreeCardLogic.HIGH_CARD, ThreeCardLogic.evalHand(null),
                    "Should return HIGH_CARD for null hand");
    }
    
    // ==================== evalPPWinnings Tests ====================
    
    @Test
    public void testPPWinningsStraightFlush() {
        // Straight flush pays 40:1
        hand.add(new Card('D', 5));
        hand.add(new Card('D', 6));
        hand.add(new Card('D', 7));
        
        assertEquals(400, ThreeCardLogic.evalPPWinnings(hand, 10),
                    "Straight flush should pay 40:1");
    }
    
    @Test
    public void testPPWinningsThreeOfAKind() {
        // Three of a kind pays 30:1
        hand.add(new Card('S', 9));
        hand.add(new Card('H', 9));
        hand.add(new Card('D', 9));
        
        assertEquals(150, ThreeCardLogic.evalPPWinnings(hand, 5),
                    "Three of a kind should pay 30:1");
    }
    
    @Test
    public void testPPWinningsStraight() {
        // Straight pays 6:1
        hand.add(new Card('S', 10));
        hand.add(new Card('H', 11));
        hand.add(new Card('D', 12));
        
        assertEquals(120, ThreeCardLogic.evalPPWinnings(hand, 20),
                    "Straight should pay 6:1");
    }
    
    @Test
    public void testPPWinningsFlush() {
        // Flush pays 3:1
        hand.add(new Card('H', 2));
        hand.add(new Card('H', 9));
        hand.add(new Card('H', 14));
        
        assertEquals(45, ThreeCardLogic.evalPPWinnings(hand, 15),
                    "Flush should pay 3:1");
    }
    
    @Test
    public void testPPWinningsPair() {
        // Pair pays 1:1
        hand.add(new Card('S', 6));
        hand.add(new Card('H', 6));
        hand.add(new Card('D', 10));
        
        assertEquals(25, ThreeCardLogic.evalPPWinnings(hand, 25),
                    "Pair should pay 1:1");
    }
    
    @Test
    public void testPPWinningsHighCard() {
        // High card loses the bet (returns 0)
        hand.add(new Card('S', 3));
        hand.add(new Card('H', 8));
        hand.add(new Card('D', 11));
        
        assertEquals(0, ThreeCardLogic.evalPPWinnings(hand, 10),
                    "High card should lose pair plus bet");
    }
    
    @Test
    public void testPPWinningsZeroBet() {
        // Test with zero bet
        hand.add(new Card('H', 5));
        hand.add(new Card('H', 6));
        hand.add(new Card('H', 7));
        
        assertEquals(0, ThreeCardLogic.evalPPWinnings(hand, 0),
                    "Should return 0 for zero bet");
    }
    
    // ==================== compareHands Tests ====================
    
    @Test
    public void testCompareHandsPlayerWinsByRank() {
        // Player has flush, dealer has pair
        ArrayList<Card> playerHand = new ArrayList<>();
        playerHand.add(new Card('H', 2));
        playerHand.add(new Card('H', 7));
        playerHand.add(new Card('H', 10));
        
        ArrayList<Card> dealerHand = new ArrayList<>();
        dealerHand.add(new Card('S', 5));
        dealerHand.add(new Card('D', 5));
        dealerHand.add(new Card('C', 9));
        
        assertEquals(2, ThreeCardLogic.compareHands(dealerHand, playerHand),
                    "Player should win with better hand rank");
    }
    
    @Test
    public void testCompareHandsDealerWinsByRank() {
        // Dealer has three of a kind, player has straight
        ArrayList<Card> playerHand = new ArrayList<>();
        playerHand.add(new Card('S', 7));
        playerHand.add(new Card('H', 8));
        playerHand.add(new Card('D', 9));
        
        ArrayList<Card> dealerHand = new ArrayList<>();
        dealerHand.add(new Card('S', 4));
        dealerHand.add(new Card('H', 4));
        dealerHand.add(new Card('D', 4));
        
        assertEquals(1, ThreeCardLogic.compareHands(dealerHand, playerHand),
                    "Dealer should win with better hand rank");
    }
    
    @Test
    public void testCompareHandsPlayerWinsByHighCard() {
        // Both have high card, player has King, dealer has Queen
        ArrayList<Card> playerHand = new ArrayList<>();
        playerHand.add(new Card('S', 2));
        playerHand.add(new Card('H', 8));
        playerHand.add(new Card('D', 13));  // King
        
        ArrayList<Card> dealerHand = new ArrayList<>();
        dealerHand.add(new Card('C', 3));
        dealerHand.add(new Card('S', 7));
        dealerHand.add(new Card('H', 12));  // Queen
        
        assertEquals(2, ThreeCardLogic.compareHands(dealerHand, playerHand),
                    "Player should win with higher card");
    }
    
    @Test
    public void testCompareHandsDealerWinsByHighCard() {
        // Both have pair, dealer has higher high card
        ArrayList<Card> playerHand = new ArrayList<>();
        playerHand.add(new Card('S', 5));
        playerHand.add(new Card('H', 5));
        playerHand.add(new Card('D', 9));
        
        ArrayList<Card> dealerHand = new ArrayList<>();
        dealerHand.add(new Card('C', 5));
        dealerHand.add(new Card('D', 5));
        dealerHand.add(new Card('S', 14));  // Ace
        
        assertEquals(1, ThreeCardLogic.compareHands(dealerHand, playerHand),
                    "Dealer should win with higher card");
    }
    
    @Test
    public void testCompareHandsTie() {
        // Both have same hand (very rare)
        ArrayList<Card> playerHand = new ArrayList<>();
        playerHand.add(new Card('S', 10));
        playerHand.add(new Card('H', 10));
        playerHand.add(new Card('D', 13));
        
        ArrayList<Card> dealerHand = new ArrayList<>();
        dealerHand.add(new Card('C', 10));
        dealerHand.add(new Card('D', 10));
        dealerHand.add(new Card('S', 13));
        
        assertEquals(0, ThreeCardLogic.compareHands(dealerHand, playerHand),
                    "Should be a tie with same hands");
    }
    
    // ==================== isQueenHighOrBetter Tests ====================
    
    @Test
    public void testDealerQualifiesWithPair() {
        hand.add(new Card('S', 7));
        hand.add(new Card('H', 7));
        hand.add(new Card('D', 2));
        
        assertTrue(ThreeCardLogic.isQueenHighOrBetter(hand),
                  "Dealer should qualify with a pair");
    }
    
    @Test
    public void testDealerQualifiesWithFlush() {
        hand.add(new Card('C', 3));
        hand.add(new Card('C', 8));
        hand.add(new Card('C', 10));
        
        assertTrue(ThreeCardLogic.isQueenHighOrBetter(hand),
                  "Dealer should qualify with a flush");
    }
    
    @Test
    public void testDealerQualifiesWithQueenHigh() {
        hand.add(new Card('S', 3));
        hand.add(new Card('H', 7));
        hand.add(new Card('D', 12));  // Queen
        
        assertTrue(ThreeCardLogic.isQueenHighOrBetter(hand),
                  "Dealer should qualify with Queen high");
    }
    
    @Test
    public void testDealerQualifiesWithKingHigh() {
        hand.add(new Card('S', 2));
        hand.add(new Card('H', 9));
        hand.add(new Card('D', 13));  // King
        
        assertTrue(ThreeCardLogic.isQueenHighOrBetter(hand),
                  "Dealer should qualify with King high");
    }
    
    @Test
    public void testDealerQualifiesWithAceHigh() {
        hand.add(new Card('S', 5));
        hand.add(new Card('H', 8));
        hand.add(new Card('D', 14));  // Ace
        
        assertTrue(ThreeCardLogic.isQueenHighOrBetter(hand),
                  "Dealer should qualify with Ace high");
    }
    
    @Test
    public void testDealerDoesNotQualify() {
        hand.add(new Card('S', 3));
        hand.add(new Card('H', 7));
        hand.add(new Card('D', 11));  // Jack (not Queen or better)
        
        assertFalse(ThreeCardLogic.isQueenHighOrBetter(hand),
                   "Dealer should not qualify with Jack high");
    }
    
    @Test
    public void testDealerDoesNotQualifyLowCards() {
        hand.add(new Card('S', 2));
        hand.add(new Card('H', 4));
        hand.add(new Card('D', 9));
        
        assertFalse(ThreeCardLogic.isQueenHighOrBetter(hand),
                   "Dealer should not qualify with 9 high");
    }
}
