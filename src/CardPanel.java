import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * CardPanel renders a single playing card using images from the cards/ folder.
 * Images are cached after first load for performance across multiple rounds.
 */
public class CardPanel extends JPanel {

    // Card display size (images are scaled to this)
    public static final int CARD_WIDTH  = 90;
    public static final int CARD_HEIGHT = 126;

    // Shared image cache — loaded once, reused across all CardPanel instances
    private static final Map<String, BufferedImage> imageCache = new HashMap<>();
    private static BufferedImage backImage = null;
    private static final String CARDS_FOLDER = "cards/";

    private Card card;

    public CardPanel(Card card) {
        this.card = card;
        setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        setOpaque(false);
    }

    public void setCard(Card card) {
        this.card = card;
        repaint();
    }

    public Card getCard() {
        return card;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        BufferedImage img = card.isFaceDown() ? getBackImage() : getCardImage(card);

        if (img != null) {
            // Draw drop shadow
            g2.setColor(new Color(0, 0, 0, 50));
            g2.fillRoundRect(3, 3, CARD_WIDTH - 1, CARD_HEIGHT - 1, 10, 10);
            // Draw card image scaled to fit
            g2.drawImage(img, 0, 0, CARD_WIDTH, CARD_HEIGHT, null);
        } else {
            // Fallback if image fails to load — draw a plain card
            drawFallback(g2);
        }

        g2.dispose();
    }

    /** Loads and caches the image for a specific card. */
    private static BufferedImage getCardImage(Card card) {
        String fileName = card.getImageFileName();
        if (!imageCache.containsKey(fileName)) {
            imageCache.put(fileName, loadImage(CARDS_FOLDER + fileName));
        }
        return imageCache.get(fileName);
    }

    /** Loads and caches the card back image. */
    private static BufferedImage getBackImage() {
        if (backImage == null) {
            // Try common back image names from the PNG-cards pack
            backImage = loadImage(CARDS_FOLDER + "back.png");
            if (backImage == null) backImage = loadImage(CARDS_FOLDER + "card_back.png");
            if (backImage == null) backImage = loadImage(CARDS_FOLDER + "back_of_card.png");
        }
        return backImage;
    }

    /** Reads an image file from disk. Returns null if not found. */
    private static BufferedImage loadImage(String path) {
        try {
            File file = new File(path);
            if (file.exists()) {
                return ImageIO.read(file);
            } else {
                System.err.println("Card image not found: " + path);
                return null;
            }
        } catch (IOException e) {
            System.err.println("Failed to load image: " + path + " — " + e.getMessage());
            return null;
        }
    }

    /** Fallback renderer if image files are missing. */
    private void drawFallback(Graphics2D g2) {
        int w = CARD_WIDTH - 2, h = CARD_HEIGHT - 2;
        boolean isRed = card.getSuit() == Suit.HEARTS || card.getSuit() == Suit.DIAMONDS;
        Color suitColor = isRed ? new Color(200, 30, 30) : new Color(15, 15, 15);

        g2.setColor(card.isFaceDown() ? new Color(30, 60, 120) : new Color(255, 252, 240));
        g2.fillRoundRect(0, 0, w, h, 10, 10);
        g2.setColor(Color.GRAY);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

        if (!card.isFaceDown()) {
            g2.setColor(suitColor);
            g2.setFont(new Font("Georgia", Font.BOLD, 13));
            g2.drawString(card.getRank().getFileName().substring(0, 1).toUpperCase(), 6, 18);
        }
    }

    /** Clears the image cache (call between games if needed). */
    public static void clearCache() {
        imageCache.clear();
        backImage = null;
    }
}