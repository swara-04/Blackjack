import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage; // BufferedImage class for storing images in memory
import java.io.File;
import java.io.IOException;
import java.util.HashMap; // To cache images
import java.util.Map; // To cache images
import javax.imageio.ImageIO; // For reading image files

// CardPanel renders a single playing card using images from the cards/ folder.
// Images are cached after first load for performance across multiple rounds.
public class CardPanel extends JPanel {

    // Fixed size each card will be displayed at
    public static final int CARD_WIDTH  = 90;
    public static final int CARD_HEIGHT = 126;

    // Cache so we don't reload the same images from disk over and over
    private static final Map<String, BufferedImage> imageCache = new HashMap<>();
    private static BufferedImage backImage = null;
    private static final String CARDS_FOLDER = "cards/";

    private Card card; // The card this panel is currently showing

    public CardPanel(Card card) {
        this.card = card;
        setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        setOpaque(false); // Lets background show through
    }

    // Updates the card and redraws the panel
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

        // Use Graphics2D for better rendering quality and transformations
        // Enable anti-aliasing and smooth scaling
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Choose image depending on whether the card is face down or up
        BufferedImage img = card.isFaceDown() ? getBackImage() : getCardImage(card);

        if (img != null) {
            // Draw drop shadow
            g2.setColor(new Color(0, 0, 0, 50));
            g2.fillRoundRect(3, 3, CARD_WIDTH - 1, CARD_HEIGHT - 1, 10, 10);
            // Draw card image scaled to fit
            g2.drawImage(img, 0, 0, CARD_WIDTH, CARD_HEIGHT, null);
        } else {
            // Fallback if image fails to load
            // Draw a plain card as a backup
            drawFallback(g2);
        }

        g2.dispose();
    }

    // Loads and caches the front image for a card
    private static BufferedImage getCardImage(Card card) {
        String fileName = card.getImageFileName();
        if (!imageCache.containsKey(fileName)) {
            imageCache.put(fileName, loadImage(CARDS_FOLDER + fileName));
        }
        return imageCache.get(fileName);
    }

    // Loads and caches the back image for cards
    private static BufferedImage getBackImage() {
        if (backImage == null) {
            // Try common back image names from the PNG-cards pack
            backImage = loadImage(CARDS_FOLDER + "back.png");
            if (backImage == null) backImage = loadImage(CARDS_FOLDER + "card_back.png");
            if (backImage == null) backImage = loadImage(CARDS_FOLDER + "back_of_card.png");
        }
        return backImage;
    }

    // Read image from disk with error handling
    // Returns null if loading fails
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

    // Fallback renderer if image files are missing
    private void drawFallback(Graphics2D g2) {
        int w = CARD_WIDTH - 2, h = CARD_HEIGHT - 2;
        boolean isRed = card.getSuit() == Suit.HEARTS || card.getSuit() == Suit.DIAMONDS;
        Color suitColor = isRed ? new Color(200, 30, 30) : new Color(15, 15, 15);

        // Draw card background
        g2.setColor(card.isFaceDown() ? new Color(30, 60, 120) : new Color(255, 252, 240));
        g2.fillRoundRect(0, 0, w, h, 10, 10);

        // Draw border
        g2.setColor(Color.GRAY);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

        // Draw rank and suit if face up
        if (!card.isFaceDown()) {
            g2.setColor(suitColor);
            g2.setFont(new Font("Georgia", Font.BOLD, 13));
            g2.drawString(card.getRank().getFileName().substring(0, 1).toUpperCase(), 6, 18);
        }
    }

    // Clears the image cache
    // Call between games if needed
    public static void clearCache() {
        imageCache.clear();
        backImage = null;
    }
}