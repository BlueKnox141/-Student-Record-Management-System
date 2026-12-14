package studentrecords;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class StudentRecordsApp {
    private final StudentStore store;
    private JFrame window;

    StudentRecordsApp(StudentStore store) {
        this.store = store;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                Path directory = Path.of(System.getProperty("user.home"), ".student-records");
                Files.createDirectories(directory);
                new StudentRecordsApp(new StudentStore(directory.resolve("students.db"))).showLogin();
            } catch (IOException | SQLException error) {
                reportError(error);
                JOptionPane.showMessageDialog(null, "The local database could not be opened.",
                        "Student Records", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    void showLogin() throws SQLException {
        LoginFrame login = new LoginFrame(new Administrator(store), this::showRecords);
        show(login);
    }

    private void showRecords() throws SQLException {
        RecordsFrame records = new RecordsFrame(store, () -> {
            try {
                showLogin();
            } catch (SQLException error) {
                reportError(error);
                window.dispose();
                JOptionPane.showMessageDialog(null, "The login screen could not be reopened.",
                        "Student Records", JOptionPane.ERROR_MESSAGE);
            }
        });
        show(records);
    }

    private void show(JFrame next) {
        if (window != null) {
            window.dispose();
        }
        window = next;
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    static void reportError(Exception error) {
        System.err.println(error.getClass().getSimpleName() + " - " + error.getMessage());
    }
}
