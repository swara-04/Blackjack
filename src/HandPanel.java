import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// HandPanel is a visual component that shows a single player's hand
// It displaus the cards and shows the hand's total value, bet amount, and status
public class HandPanel extends JPanel {

    private final JPanel cardsRow; // Panel to hold card images in a row
    private final JLabel valueLabel; // Label showing hand value or status
    private final JLabel betLabel; // Label showung current bet amount
    private final List<CardPanel> cardPanels = new ArrayList<>(); // Tracks card panels

    public HandPanel() {
        setLayout(new BorderLayout(4, 6)); // Use border layout with small gaps
        setOpaque(false); // Transparent background to show table underneath

        // Cards displayed in a horizontal row
        cardsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        cardsRow.setOpaque(false);
        add(cardsRow, BorderLayout.CENTER);

        // Panel below cards to show bet and hand value/status
        JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        infoRow.setOpaque(false);
        betLabel   = makeLabel("", 12, Font.PLAIN, new Color(255, 215, 0)); // Gold color for bet
        valueLabel = makeLabel("", 13, Font.BOLD,  Color.WHITE); // White color for hand value
        infoRow.add(betLabel);
        infoRow.add(valueLabel);
        add(infoRow, BorderLayout.SOUTH);
    }

    /**
     * Refreshes the panel to reflect the current state of the hand.
     * @param hand     the Hand to display
     * @param isActive whether this is the hand currently being played (highlights border)
     */
    public void refresh(Hand hand, boolean isActive) {
        // Clear old cards
        cardsRow.removeAll();
        cardPanels.clear();

        // Add card panels for each card in hand
        for (Card c : hand.getCards()) {
            CardPanel cp = new CardPanel(c);
            cardPanels.add(cp);
            cardsRow.add(cp);
        }

        // Determine what to show in the value label based on hand status
        int val = hand.getValue();
        String valStr;
        if (hand.isSurrendered()) {
            valStr = "Surrendered";
        } else if (hand.isBust()) {
            valStr = "BUST (" + val + ")";
        } else if (hand.isBlackjack()) {
            valStr = "BLACKJACK!";
        } else {
            valStr = "Value: " + val + (hand.isSoft() && val < 21 ? " (soft)" : "");
        }

        valueLabel.setText(valStr);
        // Colour code the value label depending on status
        valueLabel.setForeground(
            hand.isBust()       ? new Color(255, 80,  80)  : // Red if busted
            hand.isBlackjack()  ? new Color(255, 215, 0)   : // Gold if blackjack
                                  Color.WHITE // White otherwise
        );

        // Show bet if it's greater than 0
        betLabel.setText(hand.getBet() > 0 ? "Bet: $" + hand.getBet() : "");

        // Gold border highlights the active hand
        if (isActive) {
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 215, 0), 2, true),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
            ));
        } else {
            setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        }

        revalidate();
        repaint();
    }

    // Utility to ceate a JLabel with consistent font, size and colour
    private static JLabel makeLabel(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Georgia", style, size));
        label.setForeground(color);
        return label;
    }
}