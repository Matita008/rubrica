package rubrica;

import javax.swing.*;

public class Main {
    private static ContactsTableApp app;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            app = new ContactsTableApp();
            app.setVisible(true);
        });

        CsvManager.load();

        SwingUtilities.invokeLater(() -> app.init());
    }

    public static void error(String message) {
        System.err.println("[E] " + message);
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(app, message, "Error", JOptionPane.ERROR_MESSAGE));
    }
}
