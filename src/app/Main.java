package app;

import database.DatabaseConnection;
import database.DatabaseInitializer;
import ui.EmployeeFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Main entry point for the HRIS Employee Management System.
 *
 * <p>
 * Verifies the {@code personnel} and {@code department} tables via
 * {@link DatabaseInitializer}, configures the native look-and-feel,
 * and launches {@link EmployeeFrame} on the Swing Event Dispatch Thread.
 * </p>
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class Main {

    /**
     * Private constructor to prevent instantiation of entry-point class.
     */
    private Main() {
    }

    /**
     * Application main method.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
            // Fall back to default Swing Look and Feel
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            DatabaseInitializer.initialize(conn);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Database initialization failed:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        SwingUtilities.invokeLater(() -> {
            EmployeeFrame frame = new EmployeeFrame();
            frame.setVisible(true);
        });
    }
}
