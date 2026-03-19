import java.util.ArrayDeque; // Double-ended queue to efficiently draw cards from the front
import java.util.ArrayList;
import java.util.Collections; // Temp list to hold all cards for shuffling
import java.util.Deque; // Interface for the double-ended queue
import java.util.List; // List interface for temp card collection

/**
 * Represents the shoe in a Blackjack game.
 * A shoe holds multiple decks of cards, allows dealing, and reshuffles automatically
 * when the remaining cards drop below a threshold.
 */
public class Shoe {
    private final Deque<Card> cards = new ArrayDeque<>(); // Cards remaining the shoe
    private final int numDecks;  // Number of decks in the shoe

    // Create a shoe with a specified number of decks and shuffle it
    public Shoe(int numDecks) {
        this.numDecks = numDecks;
        shuffle();
    }

    // Fill the shoe with cards from all decks and shuffle them 
    public void shuffle() {
        cards.clear(); // Remove any leftover cards
        List<Card> temp = new ArrayList<>();
        
        // Add all cards for each deck
        for (int d = 0; d < numDecks; d++) {
            for (Suit suit : Suit.values()) {
                for (Rank rank : Rank.values()) {
                    temp.add(new Card(rank, suit));
                }
            }
        }
        Collections.shuffle(temp); // Shuffle the combined list of cards
        cards.addAll(temp); // Add shuffled cards back to the shoe
    }

    // Deal one card from the shoe
    // Automatically reshuffle if less than 25% of cards remain
    public Card deal() {
        // Reshuffle when less than 25% remains
        if (cards.size() < numDecks * 52 * 0.25) {
            System.out.println("Reshuffling shoe...");
            shuffle();
        }
        return cards.poll(); // Remove and return the top card
    }

    // Returns the number of remiaining cards in the shoe
    public int remaining() {
        return cards.size();
    }
}