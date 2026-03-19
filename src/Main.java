import javax.swing.*;

// Main entry point for the blackjack game
// Sets the look and feel to match the system and opens the title screen
public class Main {
    // Run GUI on the Event Dispatch Thread to avoid threading issues
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set the GUI to use the system's look and feel for better integration
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Ignore exceptions if the system look isnt available and just use default
            }
            // Launch the initial screen of the game
            new TitleScreen();
        });
    }
}