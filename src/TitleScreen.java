import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TitleScreen extends JFrame {

    public TitleScreen() {
        setTitle("Blackjack");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setContentPane(buildPanel());
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel buildPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(10, 40, 18),
                                               0, getHeight(), new Color(5, 20, 10)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 6));
                for (int x = 0; x < getWidth(); x += 20) g2.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += 20) g2.drawLine(0, y, getWidth(), y);
                g2.setColor(new Color(255, 215, 0, 50));
                g2.setStroke(new BasicStroke(3f));
                g2.drawOval(20, 20, getWidth() - 40, getHeight() - 40);
                g2.setColor(new Color(255, 215, 0, 20));
                g2.drawOval(30, 30, getWidth() - 60, getHeight() - 60);
            }
        };
        panel.setPreferredSize(new Dimension(480, 340));

        // Inner column — everything stacked vertically in the center
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setOpaque(false);

        // ── Title ──
        JLabel title = new JLabel("BLACKJACK", SwingConstants.CENTER) {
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
                    new Color(255, 245, 150), 0, ty, new Color(190, 135, 0));
                g2.setPaint(gp);
                g2.drawString(text, tx, ty);
                g2.dispose();
            }
        };
        title.setFont(new Font("Georgia", Font.BOLD | Font.ITALIC, 52));
        title.setOpaque(false);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setMaximumSize(new Dimension(400, 80));

        // ── Divider ──
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 215, 0, 80));
        sep.setMaximumSize(new Dimension(300, 2));
        sep.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Name field ──
        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        nameRow.setOpaque(false);
        nameRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameRow.add(makeLabel("Your name:", 13, Font.PLAIN, new Color(200, 200, 200)));
        JTextField nameField = new JTextField("Player", 14);
        nameField.setFont(new Font("Georgia", Font.PLAIN, 13));
        nameField.setBackground(new Color(30, 60, 35));
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(Color.WHITE);
        nameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 215, 0, 100), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        nameRow.add(nameField);

        // ── Buttons ──
        JButton playBtn = makeStyledButton("PLAY", new Color(50, 170, 90), new Color(25, 110, 55));
        playBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) name = "Player";
            dispose();
            new BlackjackGame(name);
        });

        JButton instrBtn = makeStyledButton("INSTRUCTIONS", new Color(160, 120, 20), new Color(100, 75, 10));
        instrBtn.addActionListener(e -> showInstructions());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRow.add(playBtn);
        btnRow.add(instrBtn);

        col.add(Box.createVerticalStrut(10));
        col.add(title);
        col.add(Box.createVerticalStrut(16));
        col.add(sep);
        col.add(Box.createVerticalStrut(24));
        col.add(nameRow);
        col.add(Box.createVerticalStrut(20));
        col.add(btnRow);
        col.add(Box.createVerticalStrut(10));

        panel.add(col);
        return panel;
    }

    private void showInstructions() {
        JDialog dialog = new JDialog(this, "Instructions", true);
        dialog.setResizable(false);

        JPanel content = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(10, 40, 18),
                                               0, getHeight(), new Color(5, 20, 10)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        content.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JLabel dlgTitle = new JLabel("INSTRUCTIONS", SwingConstants.CENTER);
        dlgTitle.setFont(new Font("Georgia", Font.BOLD | Font.ITALIC, 22));
        dlgTitle.setForeground(new Color(255, 215, 0));
        dlgTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        content.add(dlgTitle, BorderLayout.NORTH);

        // Rules directly in a panel — no scroll
        JPanel rules = new JPanel(new GridBagLayout());
        rules.setOpaque(false);

        String[][] sections = {
            {"GOAL",         "Beat the dealer by getting closer to 21 without going over."},
            {"CARD VALUES",  "Numbers = face value  |  J, Q, K = 10  |  Ace = 1 or 11"},
            {"HIT",          "Take another card from the deck."},
            {"STAND",        "Keep your hand and end your turn."},
            {"DOUBLE DOWN",  "Double your bet and receive exactly one more card."},
            {"SPLIT",        "Split a matching pair into two separate hands."},
            {"SURRENDER",    "Fold your hand and recover half your bet back."},
            {"INSURANCE",    "Side bet when dealer shows Ace. Pays 2:1 if dealer has Blackjack."},
            {"BLACKJACK",    "Ace + any 10-value card on first deal. Pays 3:2."},
            {"DEALER RULES", "Dealer hits on soft 17, stands on hard 17 and above."},
        };

        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(5, 4, 5, 4);

        for (int i = 0; i < sections.length; i++) {
            gc.gridy = i;

            gc.gridx = 0;
            gc.weightx = 0;
            JLabel heading = new JLabel(sections[i][0]);
            heading.setFont(new Font("Georgia", Font.BOLD, 12));
            heading.setForeground(new Color(255, 215, 0));
            heading.setPreferredSize(new Dimension(120, 20));
            rules.add(heading, gc);

            gc.gridx = 1;
            gc.weightx = 1;
            JLabel body = new JLabel("<html><body style='width:260px'>" + sections[i][1] + "</body></html>");
            body.setFont(new Font("Georgia", Font.PLAIN, 12));
            body.setForeground(new Color(210, 230, 210));
            rules.add(body, gc);
        }

        content.add(rules, BorderLayout.CENTER);

        JButton closeBtn = makeStyledButton("GOT IT", new Color(160, 120, 20), new Color(100, 75, 10));
        closeBtn.addActionListener(e -> dialog.dispose());

        JPanel closePnl = new JPanel(new FlowLayout(FlowLayout.CENTER));
        closePnl.setOpaque(false);
        closePnl.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        closePnl.add(closeBtn);
        content.add(closePnl, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private static JButton makeStyledButton(String text, Color top, Color bottom) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), bottom));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(255, 255, 255, 35));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        b.setFont(new Font("Georgia", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        int w = Math.max(120, text.length() * 11 + 24);
        b.setPreferredSize(new Dimension(w, 40));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(top.brighter()); b.repaint(); }
            public void mouseExited(MouseEvent e)  { b.setBackground(top); b.repaint(); }
        });
        return b;
    }

    private static JLabel makeLabel(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Georgia", style, size));
        l.setForeground(color);
        return l;
    }
}