import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class Shoe {
    private final Deque<Card> cards = new ArrayDeque<>();
    private final int numDecks;

    public Shoe(int numDecks) {
        this.numDecks = numDecks;
        shuffle();
    }

    public void shuffle() {
        cards.clear();
        List<Card> temp = new ArrayList<>();
        for (int d = 0; d < numDecks; d++) {
            for (Suit suit : Suit.values()) {
                for (Rank rank : Rank.values()) {
                    temp.add(new Card(rank, suit));
                }
            }
        }
        Collections.shuffle(temp);
        cards.addAll(temp);
    }

    public Card deal() {
        // Reshuffle when less than 25% remains
        if (cards.size() < numDecks * 52 * 0.25) {
            System.out.println("Reshuffling shoe...");
            shuffle();
        }
        return cards.poll();
    }

    public int remaining() {
        return cards.size();
    }
}