import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BlackjackGame extends JFrame {

    // Game objects
    private final Shoe   shoe   = new Shoe(6); // Deck of cards which is just 6 decks shuffled together
    private final Dealer dealer = new Dealer(); // Dealer object controlling dealer behaviour
    private Player player; // Player object representing the user, initialized in constructor with name and starting chips
    private int activeHandIdx = 0; // Which hand the player is currently playing
    private int roundNum = 1; // Current round number

    // Game phases to control flow and button states
    private enum Phase { BETTING, PLAYER_TURN, DEALER_TURN, RESULT }
    private Phase phase = Phase.BETTING; // Star in betting phase

    private JPanel    tablePanel; // Main panel with the table background and card areas
    private JPanel    playerHandsPanel; // Panel showing all plaayer's hands
    private HandPanel dealerHandPanel; // Panel showing dealer's hand
    private JLabel    statusLabel; // Displays status messages and round results
    private JLabel    chipsLabel; // Displays current chips amount, updated after each round
    private JLabel    roundLabel; // Displays current round number
    private JButton   btnDeal, btnHit, btnStand, btnDouble, btnSplit, btnSurrender, btnNewGame;
    private JTextField betField; // Text input for the player's bet

    // Constructor
    public BlackjackGame(String playerName) {
        player = new Player(playerName, 1000); // Start player with $1000 chips
        setTitle("Blackjack " + playerName); // Window title
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        setResizable(false); // Fix window size
        buildUI(); // Build all UI
        pack(); // Size window to fit content
        setLocationRelativeTo(null); // Center window
        setVisible(true); // Show window
        updateUI(); // Initial UI refresh to show starting state
    }

    // Bet parsing
    // Returns the current bet typed in the field, or -1 if invalid
    private int parseBet() {
        try {
            return Integer.parseInt(betField.getText().trim());
        } catch (NumberFormatException e) {
            return -1; // Invalid input
        }
    }

    // Build UI
    private void buildUI() {
        // Main table background with gradient and faint grid overlay
        tablePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(22, 85, 42), 0, getHeight(), new Color(10, 52, 22)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 7));
                for (int x = 0; x < getWidth(); x += 18) g2.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += 18) g2.drawLine(0, y, getWidth(), y);
                g2.setColor(new Color(255, 215, 0, 40));
                g2.setStroke(new BasicStroke(3f));
                g2.drawOval(30, 18, getWidth() - 60, getHeight() - 36);
            }
        };
        tablePanel.setLayout(new BorderLayout(8, 8));
        tablePanel.setPreferredSize(new Dimension(860, 580));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(14, 20, 10, 20));

        // Top bar
        // Left stats, center title, right round/chips info
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel spacer = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
        spacer.setOpaque(false);
        spacer.add(makeLabel("Round 1", 12, Font.PLAIN, new Color(0, 0, 0, 0)));
        spacer.add(makeLabel("Chips: $1000", 13, Font.BOLD, new Color(0, 0, 0, 0)));

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 8));
        stats.setOpaque(false);
        roundLabel = makeLabel("Round 1", 12, Font.PLAIN, new Color(190, 225, 190));
        chipsLabel = makeLabel("Chips: $1000", 13, Font.BOLD, new Color(255, 215, 0));
        stats.add(roundLabel);
        stats.add(chipsLabel);

        // Center title with gradient text
        JLabel titleLabel = new JLabel("~ BLACKJACK ~", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                String text = getText();
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(text)) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                GradientPaint gp = new GradientPaint(0, ty - fm.getAscent(),
                    new Color(255, 240, 130), 0, ty, new Color(195, 145, 0));
                g2.setPaint(gp);
                g2.drawString(text, tx, ty);
                g2.dispose();
            }
        };
        titleLabel.setFont(new Font("Georgia", Font.BOLD | Font.ITALIC, 26));
        titleLabel.setOpaque(false);

        topBar.add(spacer, BorderLayout.WEST);
        topBar.add(titleLabel, BorderLayout.CENTER);
        topBar.add(stats, BorderLayout.EAST);
        tablePanel.add(topBar, BorderLayout.NORTH);

        // Center panel
        JPanel center = new JPanel(new GridLayout(2, 1, 0, 16));
        center.setOpaque(false);

        // Dealer zone at top
        JPanel dealerZone = new JPanel(new BorderLayout(4, 4));
        dealerZone.setOpaque(false);
        dealerZone.add(makeLabel("DEALER", 10, Font.BOLD, new Color(190, 225, 190)), BorderLayout.NORTH);
        dealerHandPanel = new HandPanel();
        dealerZone.add(dealerHandPanel, BorderLayout.CENTER);
        center.add(dealerZone);

        // Player zone
        JPanel playerZone = new JPanel(new BorderLayout(4, 4));
        playerZone.setOpaque(false);
        playerZone.add(makeLabel("YOUR HAND", 10, Font.BOLD, new Color(190, 225, 190)), BorderLayout.NORTH);
        playerHandsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        playerHandsPanel.setOpaque(false);
        playerZone.add(playerHandsPanel, BorderLayout.CENTER);
        center.add(playerZone);

        tablePanel.add(center, BorderLayout.CENTER);

        // Status bar at bottom
        statusLabel = makeLabel("Place your bet and press DEAL!", 14, Font.BOLD, Color.WHITE);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        tablePanel.add(statusLabel, BorderLayout.SOUTH);

        // Controls panel
        JPanel ctrl = new JPanel();
        ctrl.setBackground(new Color(15, 15, 22));
        ctrl.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        ctrl.setLayout(new BoxLayout(ctrl, BoxLayout.Y_AXIS));

        // Bet input row
        JPanel betRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        betRow.setOpaque(false);
        betRow.add(makeLabel("Bet: $", 13, Font.PLAIN, new Color(200, 200, 200)));

        betField = new JTextField("25", 6); // Default bet is $25
        betField.setFont(new Font("Monospaced", Font.BOLD, 13));
        betField.setBackground(new Color(30, 55, 30));
        betField.setForeground(Color.WHITE);
        betField.setCaretColor(Color.WHITE);
        betField.setHorizontalAlignment(JTextField.CENTER);
        betField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 215, 0, 80), 1),
            BorderFactory.createEmptyBorder(3, 6, 3, 6)
        ));

        btnDeal = makeButton("DEAL", new Color(35, 150, 70));
        btnDeal.addActionListener(e -> doDeal());

        // Allow pressing Enter in bet field to deal
        betField.addActionListener(e -> doDeal());

        JButton btnAllIn = makeButton("ALL IN", new Color(180, 30, 30));
        btnAllIn.addActionListener(e -> {
            betField.setText(String.valueOf(player.getChips()));
            doDeal();
        });

        betRow.add(betField);
        betRow.add(btnDeal);
        betRow.add(btnAllIn);
        ctrl.add(betRow);

        // Action buttons row for HIT, STAND, DOUBLE, SPLIT, SURRENDER, NEW GAME
        JPanel actRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        actRow.setOpaque(false);
        btnHit       = makeButton("HIT",       new Color(45,  110, 195));
        btnStand     = makeButton("STAND",     new Color(160, 45,  45));
        btnDouble    = makeButton("DOUBLE",    new Color(155, 105, 15));
        btnSplit     = makeButton("SPLIT",     new Color(95,  45,  160));
        btnSurrender = makeButton("SURRENDER", new Color(75,  75,  75));
        btnNewGame   = makeButton("NEW GAME",  new Color(28,  95,  55));

        btnHit.addActionListener(e       -> doHit());
        btnStand.addActionListener(e     -> doStand());
        btnDouble.addActionListener(e    -> doDouble());
        btnSplit.addActionListener(e     -> doSplit());
        btnSurrender.addActionListener(e -> doSurrender());
        btnNewGame.addActionListener(e   -> doNewGame());

        for (JButton b : new JButton[]{btnHit, btnStand, btnDouble, btnSplit, btnSurrender, btnNewGame})
            actRow.add(b);
        ctrl.add(actRow);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(15, 15, 22));
        root.add(tablePanel, BorderLayout.CENTER);
        root.add(ctrl, BorderLayout.SOUTH);
        setContentPane(root);
    }

    // Game actions
    // Handles starting a new deal after the player enters a bet
    private void doDeal() {
        if (phase != Phase.BETTING) return; // Only allow dealing in betting phase

        int bet = parseBet(); // Get bet from input field

        // Validate bet input
        if (bet < 0) {
            setStatus("Please enter a valid number.");
            betField.setText("");
            return;
        }
        if (bet < 5) {
            setStatus("Minimum bet is $5.");
            betField.setText("5");
            return;
        }
        if (bet > player.getChips()) {
            setStatus("Not enough chips! You only have $" + player.getChips() + ".");
            betField.setText(String.valueOf(player.getChips()));
            return;
        }

        // Reset player and dealer state for new round
        player.reset();
        dealer.reset();
        activeHandIdx = 0;
        phase = Phase.PLAYER_TURN;

        player.subtractChips(bet); // Deduct bet from player's chips
        Hand playerHand = player.addHand(bet); // Create a new had with this bet

        // Initial cards: player gets two cards, dealer gets one card visivble and one face down
        playerHand.addCard(shoe.deal());
        dealer.getHand().addCard(shoe.deal());
        playerHand.addCard(shoe.deal());
        Card hole = shoe.deal();
        hole.setFaceDown(true);
        dealer.getHand().addCard(hole);

        updateUI(); // Refresh UI to show new cards and updated chips

        // Check for immediate Blackjack
        if (playerHand.isBlackjack()) {
            setStatus("BLACKJACK!");
            Timer t = new Timer(700, e -> finishRound()); // Short delay to show blackjack message before settling round
            t.setRepeats(false);
            t.start();
            return;
        }

        // If dealer's visible card is an Ace, offer insurance bet before player's turn
        if (dealer.getHand().getCards().get(0).getRank() == Rank.ACE) {
            offerInsurance(playerHand);
        } else {
            setStatus("Your turn!");
            updateActionButtons();
        }
    }

    // Offer insurance bet if dealer shows an Ace
    private void offerInsurance(Hand playerHand) {
        int maxIns = playerHand.getBet() / 2;
        if (maxIns < 1 || player.getChips() < maxIns) {
            setStatus("Your turn!");
            updateActionButtons();
            return;
        }
        // Dialog to ask for insurance bet, showing potential payout and dealer's upcard
        int choice = JOptionPane.showConfirmDialog(this,
            "Dealer shows Ace!\nTake insurance for $" + maxIns + "?\n(Pays 2:1 if dealer has Blackjack)",
            "Insurance?", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            player.subtractChips(maxIns); // Deduct insurance bet
            dealer.reveal(); // Reveal dealer's hole card to check for Blackjack
            if (dealer.getHand().isBlackjack()) {
                player.addChips(maxIns * 3); // Insurance pays 2:1 plus return of original insurance bet
                setStatus("Dealer has Blackjack! Insurance pays 2:1.");
                updateUI();
                phase = Phase.RESULT;

                // Short delay to show insurance result before settling round
                Timer t = new Timer(1200, e -> {
                    phase = Phase.BETTING;
                    roundNum++;
                    roundLabel.setText("Round " + roundNum);
                    updateUI();
                });
                t.setRepeats(false);
                t.start();
                return;
            } else {
                setStatus("No Blackjack — insurance lost. Your turn!");
                chipsLabel.setText("Chips: $" + player.getChips());
            }
        } else {
            setStatus("Your turn!");
        }
        updateActionButtons();
    }

    // Player chooses to take another card
    private void doHit() {
        if (phase != Phase.PLAYER_TURN) return;
        Hand h = activeHand();
        h.addCard(shoe.deal()); // Deal one card
        updateUI();
        if (h.isBust()) { // If hand value exceeds 21, it's a bust and move to next hand or dealer turn
            setStatus("Bust! (" + h.getValue() + ")");
            Timer t = new Timer(600, e -> advanceHand());
            t.setRepeats(false);
            t.start();
        } else if (h.getValue() == 21) {
            advanceHand(); // Automatically stand if player hits 21
        } else {
            updateActionButtons(); // Otherwise, allow more actions on this hand
        }
    }

    // Player chooses to end their turn on the current hand
    private void doStand() {
        if (phase != Phase.PLAYER_TURN) return;
        activeHand().setStood(true);
        advanceHand();
    }

    // Player chooses to double their bet, take exactly one more card, and then stand
    private void doDouble() {
        if (phase != Phase.PLAYER_TURN) return;
        Hand h = activeHand();
        if (!h.canDouble() || player.getChips() < h.getBet()) return;
        player.subtractChips(h.getBet()); // Deduct additional bet for doubling down
        h.setBet(h.getBet() * 2); // Double the bet amount on this hand
        h.setDoubled(true);
        h.addCard(shoe.deal()); // Deal exactly one more card
        h.setStood(true); // Automatically stand after doubling down
        updateUI();
        setStatus("Doubled down to $" + h.getBet() + (h.isBust() ? " — Bust!" : "!"));
        Timer t = new Timer(700, e -> advanceHand()); // Move to next hand or dealer turn after short delay to show result of double down
        t.setRepeats(false);
        t.start();
    }

    // Plauer splits a hand if two cards are the same rank
    private void doSplit() {
        if (phase != Phase.PLAYER_TURN) return;
        Hand h = activeHand();
        if (!h.canSplit() || player.getChips() < h.getBet() || player.getHands().size() >= 4) return;

        // Move second card to new hand
        Card second = h.getCards().remove(1);
        player.subtractChips(h.getBet());
        Hand newHand = new Hand(h.getBet());
        newHand.addCard(second);
        player.getHands().add(activeHandIdx + 1, newHand);

        // Deal new cards to both hands
        h.addCard(shoe.deal());
        newHand.addCard(shoe.deal());

        boolean splitAces = h.getCards().get(0).getRank() == Rank.ACE;
        if (splitAces) {
            h.setStood(true);
            newHand.setStood(true);
            setStatus("Split Aces — one card each.");
            updateUI();
            Timer t = new Timer(800, e -> advanceHand());
            t.setRepeats(false);
            t.start();
        } else {
            setStatus("Hand split! Play Hand 1 first.");
            updateUI();
            updateActionButtons();
        }
    }

    // Player chooses to surrender, giving up half their bet and ending their turn immediately
    private void doSurrender() {
        if (phase != Phase.PLAYER_TURN) return;
        Hand h = activeHand();
        if (h.getCards().size() != 2) return; // Only allowed on first two cards
        h.setSurrendered(true);
        h.setStood(true);
        player.addChips(h.getBet() / 2); // Return half the bet to the player
        setStatus("Surrendered — $" + (h.getBet() / 2) + " returned.");
        updateUI();
        Timer t = new Timer(600, e -> advanceHand());
        t.setRepeats(false);
        t.start();
    }

    // Reset game entirely
    private void doNewGame() {
        player.setChips(1000);
        roundNum = 1;
        player.reset();
        dealer.reset();
        phase = Phase.BETTING;
        activeHandIdx = 0;
        betField.setText("");
        setStatus("New game! Place your bet.");
        updateUI();
    }

    // Hand flow
    // Returns the currently active hand that the player is playing
    private Hand activeHand() {
        return player.getHands().get(activeHandIdx);
    }

    // Move to next active hand or start dealer turn if done
    private void advanceHand() {
        activeHandIdx++;
        while (activeHandIdx < player.getHands().size()) {
            Hand h = player.getHands().get(activeHandIdx);
            if (!h.isStood() && !h.isBust() && !h.isSurrendered()) break;
            activeHandIdx++;
        }
        updateUI();

        if (activeHandIdx >= player.getHands().size()) {
            phase = Phase.DEALER_TURN;
            setStatus("Dealer's turn...");
            Timer t = new Timer(500, e -> runDealerTurn());
            t.setRepeats(false);
            t.start();
        } else {
            setStatus("Play Hand " + (activeHandIdx + 1) + "!");
            updateActionButtons();
        }
    }

    // Dealer plays according to house rules: hit until 17 or higher, with soft 17 rule applied
    private void runDealerTurn() {
        boolean allDone = player.getHands().stream()
            .allMatch(h -> h.isBust() || h.isSurrendered());
        dealer.reveal();
        updateUI();

        if (allDone) { finishRound(); return; }

        Timer timer = new Timer(750, null);
        timer.addActionListener(e -> {
            if (dealer.shouldHit()) {
                dealer.getHand().addCard(shoe.deal());
                updateUI();
                setStatus("Dealer hits... (" + dealer.getHand().getValue() + ")");
            } else {
                ((Timer) e.getSource()).stop();
                finishRound();
            }
        });
        timer.start();
    }

    // Settle round
    // Calculate results for all player hands and adjust chips
    private void finishRound() {
        phase = Phase.RESULT;
        dealer.reveal();
        updateUI();

        int     dVal  = dealer.getHand().getValue();
        boolean dBust = dealer.getHand().isBust();
        boolean dBJ   = dealer.getHand().isBlackjack();

        StringBuilder sb = new StringBuilder(
            "<html><div style='text-align:center;font-family:Georgia'>");
        int net = 0;

        for (int i = 0; i < player.getHands().size(); i++) {
            Hand h = player.getHands().get(i);
            String lbl = player.getHands().size() > 1 ? "Hand " + (i + 1) : "Your hand";
            int pVal = h.getValue();
            String result;

            // Compare each hand against dealer
            if (h.isSurrendered()) {
                result = lbl + ": Surrendered ($" + (h.getBet() / 2) + " back)";
            } else if (h.isBust()) {
                result = lbl + ": BUST — Lost $" + h.getBet();
                net -= h.getBet();
            } else if (h.isBlackjack() && !dBJ) {
                int pay = (int)(h.getBet() * 1.5);
                result = lbl + ": BLACKJACK! Win $" + pay;
                player.addChips(h.getBet() + pay);
                net += pay;
            } else if (dBJ && !h.isBlackjack()) {
                result = lbl + ": Dealer Blackjack — Lost $" + h.getBet();
                net -= h.getBet();
            } else if (h.isBlackjack() && dBJ) {
                result = lbl + ": Both Blackjack — Push";
                player.addChips(h.getBet());
            } else if (dBust) {
                result = lbl + ": Dealer Bust — Win $" + h.getBet() + "!";
                player.addChips(h.getBet() * 2);
                net += h.getBet();
            } else if (pVal > dVal) {
                result = lbl + ": " + pVal + " vs " + dVal + " — Win $" + h.getBet() + "!";
                player.addChips(h.getBet() * 2);
                net += h.getBet();
            } else if (pVal == dVal) {
                result = lbl + ": " + pVal + " vs " + dVal + " — Push";
                player.addChips(h.getBet());
            } else {
                result = lbl + ": " + pVal + " vs " + dVal + " — Lost $" + h.getBet();
                net -= h.getBet();
            }

            sb.append(result).append("<br>");
        }

        // Show net result with colour coding
        String color = net > 0 ? "#90EE90" : net < 0 ? "#FF8080" : "#FFD700";
        String sumText = net > 0 ? "+$" + net : net < 0 ? "-$" + Math.abs(net) : "Push";
        sb.append("<br><b><font color='").append(color).append("'>")
          .append(sumText).append("</font></b></div></html>");

        setStatus(sb.toString());
        chipsLabel.setText("Chips: $" + player.getChips());

        phase = Phase.BETTING;
        roundNum++;
        roundLabel.setText("Round " + roundNum);
        updateActionButtons();

        if (player.getChips() <= 0) {
            setStatus("<html><center>Out of chips! Click NEW GAME to restart.</center></html>");
        }
    }

    // UI refresh
    // Redraw dealer and player hands
    private void updateUI() {
        chipsLabel.setText("Chips: $" + player.getChips());
        dealerHandPanel.refresh(dealer.getHand(), false);

        playerHandsPanel.removeAll();
        for (int i = 0; i < player.getHands().size(); i++) {
            HandPanel hp = new HandPanel();
            boolean isActive = (phase == Phase.PLAYER_TURN && i == activeHandIdx);
            hp.refresh(player.getHands().get(i), isActive);
            playerHandsPanel.add(hp);
        }
        playerHandsPanel.revalidate();
        playerHandsPanel.repaint();

        updateActionButtons();
        tablePanel.revalidate();
        tablePanel.repaint();
    }

    // Enable or disable buttons based on current phase and hand state
    private void updateActionButtons() {
        boolean betting    = (phase == Phase.BETTING);
        boolean playerTurn = (phase == Phase.PLAYER_TURN);

        betField.setEnabled(betting);
        btnDeal.setEnabled(betting && player.getChips() > 0);
        btnNewGame.setEnabled(true);

        if (playerTurn && !player.getHands().isEmpty() && activeHandIdx < player.getHands().size()) {
            Hand h = activeHand();
            btnHit.setEnabled(!h.isStood() && !h.isBust());
            btnStand.setEnabled(!h.isStood() && !h.isBust());
            btnDouble.setEnabled(h.canDouble() && player.getChips() >= h.getBet());
            btnSplit.setEnabled(h.canSplit() && player.getChips() >= h.getBet() && player.getHands().size() < 4);
            btnSurrender.setEnabled(h.getCards().size() == 2);
        } else {
            btnHit.setEnabled(false);
            btnStand.setEnabled(false);
            btnDouble.setEnabled(false);
            btnSplit.setEnabled(false);
            btnSurrender.setEnabled(false);
        }
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    // Helpers
    // Creates a styled JLabel for the game UI
    private static JLabel makeLabel(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Georgia", style, size)); 
        l.setForeground(color);
        return l;
    }

    // Creates a styled JButton with specified background color and hover effect
    private static JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Georgia", Font.BOLD, 11));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        int btnWidth = Math.max(110, text.length() * 11 + 24);
        b.setPreferredSize(new Dimension(btnWidth, 32));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(bg.brighter()); }
            public void mouseExited(MouseEvent e)  { b.setBackground(bg); }
        });
        return b;
    }
}