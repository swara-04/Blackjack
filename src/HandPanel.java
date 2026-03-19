import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * HandPanel displays a hand of cards as a horizontal row,
 * with a value label and bet label underneath.
 */
public class HandPanel extends JPanel {

    private final JPanel cardsRow;
    private final JLabel valueLabel;
    private final JLabel betLabel;
    private final List<CardPanel> cardPanels = new ArrayList<>();

    public HandPanel() {
        setLayout(new BorderLayout(4, 6));
        setOpaque(false);

        // Cards displayed in a horizontal row
        cardsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        cardsRow.setOpaque(false);
        add(cardsRow, BorderLayout.CENTER);

        // Info row below cards
        JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        infoRow.setOpaque(false);
        betLabel   = makeLabel("", 12, Font.PLAIN, new Color(255, 215, 0));
        valueLabel = makeLabel("", 13, Font.BOLD,  Color.WHITE);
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
        cardsRow.removeAll();
        cardPanels.clear();

        for (Card c : hand.getCards()) {
            CardPanel cp = new CardPanel(c);
            cardPanels.add(cp);
            cardsRow.add(cp);
        }

        // Build value string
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
        valueLabel.setForeground(
            hand.isBust()       ? new Color(255, 80,  80)  :
            hand.isBlackjack()  ? new Color(255, 215, 0)   :
                                  Color.WHITE
        );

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

    private static JLabel makeLabel(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Georgia", style, size));
        label.setForeground(color);
        return label;
    }
}