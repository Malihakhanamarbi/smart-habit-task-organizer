import database.DatabaseManager;
import ui.LoginScreen;
import javax.swing.*;

/*
 * ============================================================
 *  FILE: Main.java (Entry Point)
 * ============================================================
 *  This is the starting point of the application. It:
 *    1. Configures the look-and-feel of the UI
 *    2. Creates the DatabaseManager (connects to SQLite)
 *    3. Launches the Login Screen
 *
 *  SEPARATION OF CONCERNS:
 *    Main.java only launches the app. All logic is organized
 *    into packages: model, service, database, ui.
 * ============================================================
 */
public class Main {
    public static void main(String[] args) {
        // Run GUI code on the Event Dispatch Thread (Swing best practice)
        SwingUtilities.invokeLater(() -> {
            // Set system look-and-feel for native buttons/dialogs
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Falls back to default look-and-feel (not a critical error)
                System.out.println("[UI] Using default look and feel.");
            }

            // Create database connection (handles table creation)
            DatabaseManager db = new DatabaseManager();

            // Launch the login screen
            new LoginScreen(db).show();
        });
    }
}
