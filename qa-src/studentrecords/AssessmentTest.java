package studentrecords;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public final class AssessmentTest {
    private static final String PASSWORD = "AssessmentDemo!27";
    private static final String[] COLUMNS = {"Roll Number", "Name", "Course", "Academic Year",
            "Email Address", "Phone Number", "Gender"};
    private static final Student ASHA = new Student("CSE-026", "Asha Sen", "B.Tech - CSE", 2026,
            "asha.sen@example.org", "0987654321", "Female");
    private static final Student ROHAN = new Student("ECE-014", "Rohan Das", "B.Tech - ECE", 2025,
            "rohan.das@example.org", "9876501234", "Male");
    private static final Student MIRA = new Student("CSE-041", "Mira Roy", "B.Tech - CSE", 2026,
            "mira.roy@example.org", "9876512345", "Other");
    private static final Student UPDATED = new Student("CSE-029", "Asha Sen", "B.Tech - CSE", 2027,
            "asha.s@example.org", "0987654321", "Female");

    private static Path screenshots;
    private static int total;
    private static int passed;
    private static final List<CaseResult> results = new ArrayList<>();
    private static final List<Observation> observations = new ArrayList<>();

    record Observation(String item, String expected, String observed) { }
    record CaseResult(String id, String name, boolean passed, List<Observation> observations, String failure) { }

    static List<CaseResult> results() {
        return List.copyOf(results);
    }

    private AssessmentTest() { }

    public static void main(String[] args) throws Exception {
        try {
            if (args.length != 0 && "--reopen".equals(args[0])) {
                if (args.length > 1) {
                    screenshots = Path.of(args[1]);
                }
                verifyReopening();
                return;
            }
            if (args.length != 0) {
                screenshots = Files.createDirectories(Path.of(args[0]));
            }
            Path profile = Files.createTempDirectory("student-records-assessment-");
            System.setProperty("user.home", profile.toString());
            Path database = profile.resolve(".student-records/students.db");
            System.out.println("Java " + Runtime.version() + " | " + System.getProperty("os.name"));
            StudentRecordsApp.main(new String[0]);
            onEdt(() -> {
                runCases(database);
                return null;
            });
            test("T26", "Restart preserves administrator login, add, update and deletion", () -> restart(profile));
            test("T27", "Database write failure keeps the form and shows a recoverable error",
                    () -> onEdt(() -> { storageFailure(profile.resolve("failure.db")); return null; }));
            System.out.printf("%nResult: %d/%d cases passed.%n", passed, total);
            if (passed != total) {
                throw new AssertionError("One or more assessment checks failed.");
            }
        } finally {
            onEdt(() -> {
                for (Window window : Window.getWindows()) {
                    window.dispose();
                }
                return null;
            });
        }
    }

    private static void runCases(Path database) throws Exception {
        JFrame login = window("loginFrame");
        test("T01", "First launch opens the password setup with the directory gated", () -> {
            equal("Setup button", "Create administrator", component(login, "signIn", JButton.class).getText());
            equal("Username", "admin", text(login, "username").getText());
            equal("Student records window open", false, visibleWindow("recordsFrame") != null);
            capture(login, "01-setup.png");
        });
        test("T02", "Setup rejects mismatched passwords", () -> {
            submitSetup(login, PASSWORD, "different password");
            status(login, "loginStatus", "The passwords do not match.");
        });
        test("T03", "Setup rejects a short password", () -> {
            submitSetup(login, "short", "short");
            status(login, "loginStatus", "Use a password of 8 to 128 characters.");
        });
        test("T04", "Setup saves a salted password hash and returns to sign in", () -> {
            submitSetup(login, PASSWORD, PASSWORD);
            status(login, "loginStatus", "Administrator created. You can now sign in.");
            equal("Sign-in button", "Sign in", component(login, "signIn", JButton.class).getText());
            StudentStore.AdminSecret secret = new StudentStore(database).adminSecret();
            equal("Stored salt length in bytes", 16, secret.salt().length);
            equal("Stored hash length in bytes", 32, secret.hash().length);
            equal("Student records window open", false, visibleWindow("recordsFrame") != null);
        });
        test("T05", "Wrong password is rejected", () -> {
            signIn(login, "admin", "incorrect password");
            status(login, "loginStatus", "Invalid username or password.");
            equal("Student records window open", false, visibleWindow("recordsFrame") != null);
        });
        test("T06", "Wrong username is rejected", () -> {
            signIn(login, "staff", PASSWORD);
            status(login, "loginStatus", "Invalid username or password.");
            equal("Student records window open", false, visibleWindow("recordsFrame") != null);
        });
        test("T07", "Correct credentials open the empty directory", () -> {
            signIn(login, "admin", PASSWORD);
            JFrame records = window("recordsFrame");
            equal("Visible student rows", 0, table(records).getRowCount());
            equal("Directory message", "No student records yet.", label(records, "recordCount").getText());
            equal("Update enabled", false, component(records, "update", JButton.class).isEnabled());
            equal("Delete enabled", false, component(records, "delete", JButton.class).isEnabled());
        });

        JFrame records = window("recordsFrame");
        test("T08", "An incomplete record is rejected", () -> {
            click(records, "add");
            status(records, "recordStatus", "Complete all seven student fields.");
            equal("Visible student rows", 0, table(records).getRowCount());
        });
        invalid(records, "T09", "Malformed roll number is rejected", "roll", "CSE 26",
                "Use up to 24 letters, digits or hyphens for roll number.");
        invalid(records, "T10", "Malformed student name is rejected", "studentName", "Asha 123",
                "Enter a valid student name (up to 80 characters).");
        invalid(records, "T11", "Invalid academic year is rejected", "year", "26",
                "Enter a four-digit academic year from 1900 to 2199.");
        invalid(records, "T12", "Malformed email address is rejected", "email", "asha.example.org",
                "Enter a valid email address.");
        invalid(records, "T13", "Malformed phone number is rejected", "phone", "09876ABC21",
                "Enter a 10-digit phone number.");
        test("T14", "Gender selection is required", () -> {
            click(records, "clear");
            fill(records, ASHA, false);
            click(records, "add");
            status(records, "recordStatus", "Complete all seven student fields.");
            equal("Visible student rows", 0, table(records).getRowCount());
        });
        test("T15", "Add three valid records and show the exact success feedback", () -> {
            for (Student student : new Student[]{ASHA, ROHAN, MIRA}) {
                fill(records, student, true);
                click(records, "add");
                status(records, "recordStatus", "Student " + student.roll() + " added.");
                equal("Course field after adding", "", component(records, "course", JComboBox.class).getEditor().getItem());
            }
            assertRolls(records, ASHA.roll(), MIRA.roll(), ROHAN.roll());
            equal("Directory message", "3 students", label(records, "recordCount").getText());
            capture(records, "03-directory.png");
        });
        test("T16", "JTable headers, column order, seven values, scrolling and selection match the output format", () -> {
            JTable table = table(records);
            equal("Visible table columns", COLUMNS.length, table.getColumnCount());
            for (int column = 0; column < COLUMNS.length; column++) {
                equal("Header " + (column + 1), COLUMNS[column], table.getColumnName(column));
            }
            assertRow(table, 0, ASHA);
            assertRow(table, 1, MIRA);
            assertRow(table, 2, ROHAN);
            equal("Table cells accept direct edits", false, table.isCellEditable(0, 0));
            JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, table);
            Dimension originalSize = records.getSize();
            try {
                records.setSize(records.getMinimumSize());
                records.validate();
                equal("Horizontal scrollbar at minimum width", true, scroll.getHorizontalScrollBar().isVisible());
            } finally {
                records.setSize(originalSize);
                records.validate();
            }
            table.getRowSorter().toggleSortOrder(1);
            table.getRowSorter().toggleSortOrder(1);
            assertRolls(records, ROHAN.roll(), MIRA.roll(), ASHA.roll());
            select(records, ASHA.roll());
            equal("Phone in the editor after row selection", ASHA.phone(), text(records, "phone").getText());
            equal("Roll number in the editor after row selection", ASHA.roll(), text(records, "roll").getText());
            table.getRowSorter().setSortKeys(null);
            click(records, "clear");
        });
        test("T17", "Duplicate roll number is rejected across spaces and letter case", () -> {
            fill(records, ASHA, true);
            text(records, "roll").setText(" cse-026 ");
            click(records, "add");
            status(records, "recordStatus", "Roll number CSE-026 already exists.");
            assertRolls(records, ASHA.roll(), MIRA.roll(), ROHAN.roll());
        });
        test("T18", "Search by roll number finds a partial case-insensitive match", () -> {
            find(records, "Roll Number", " ece-01 ");
            assertRolls(records, ROHAN.roll());
            equal("Search message", "1 of 3 students", label(records, "recordCount").getText());
        });
        test("T19", "Search by name finds the intended student", () -> {
            find(records, "Name", "sEn");
            assertRolls(records, ASHA.roll());
        });
        test("T20", "Search by course returns both matching students and supports editing a result", () -> {
            find(records, "Course", "b.tech - cse");
            assertRolls(records, ASHA.roll(), MIRA.roll());
            select(records, ASHA.roll());
            equal("Editor title after selecting a search result", "Edit student", label(records, "formTitle").getText());
            capture(records, "04-search-edit.png");
        });
        test("T21", "No-match and blank-search output, then Show all", () -> {
            find(records, "Name", "Missing Student");
            equal("Visible rows for missing query", 0, table(records).getRowCount());
            equal("Search message for missing query", "No matching students.", label(records, "recordCount").getText());
            capture(records, "T21.png");
            text(records, "searchText").setText("   ");
            text(records, "searchText").postActionEvent();
            assertRolls(records, ASHA.roll(), MIRA.roll(), ROHAN.roll());
            find(records, "Name", "Rohan");
            click(records, "showAll");
            assertRolls(records, ASHA.roll(), MIRA.roll(), ROHAN.roll());
            equal("Search box after Show all", "", text(records, "searchText").getText());
        });
        test("T22", "Update a selected record and show changed roll, year and email", () -> {
            select(records, ASHA.roll());
            fill(records, UPDATED, true);
            click(records, "update");
            status(records, "recordStatus", "Student CSE-029 updated.");
            assertRolls(records, UPDATED.roll(), MIRA.roll(), ROHAN.roll());
            assertRow(table(records), 0, UPDATED);
        });
        test("T23", "Duplicate roll update is rejected without changing either row", () -> {
            select(records, UPDATED.roll());
            text(records, "roll").setText(MIRA.roll());
            click(records, "update");
            status(records, "recordStatus", "Roll number CSE-041 already exists.");
            assertRow(table(records), 0, UPDATED);
            assertRow(table(records), 1, MIRA);
        });
        test("T24", "Canceling the delete dialog leaves the selected row intact", () -> {
            select(records, ROHAN.roll());
            answerDelete(records, "Cancel");
            status(records, "recordStatus", "Deletion canceled.");
            assertRolls(records, UPDATED.roll(), MIRA.roll(), ROHAN.roll());
        });
        test("T25", "Confirming delete removes the row and sign-out reopens login", () -> {
            answerDelete(records, "Delete");
            status(records, "recordStatus", "Student ECE-014 deleted.");
            assertRolls(records, UPDATED.roll(), MIRA.roll());
            capture(records, "T25.png");
            click(records, "signOut");
            equal("Student records window open after sign-out", false, visibleWindow("recordsFrame") != null);
            JFrame returned = window("loginFrame");
            equal("Sign-in button after sign-out", "Sign in", component(returned, "signIn", JButton.class).getText());
            capture(returned, "02-sign-in.png");
            returned.dispose();
        });
    }

    private static void invalid(JFrame records, String id, String description, String field,
                                String value, String expected) {
        test(id, description, () -> {
            fill(records, ASHA, true);
            text(records, field).setText(value);
            click(records, "add");
            status(records, "recordStatus", expected);
            equal("Visible student rows", 0, table(records).getRowCount());
        });
    }

    private static void restart(Path profile) throws Exception {
        Path log = profile.resolve("reopen.txt");
        List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "--enable-native-access=ALL-UNNAMED", "-Duser.home=" + profile, "-cp", System.getProperty("java.class.path"),
                AssessmentTest.class.getName(), "--reopen"));
        if (screenshots != null) {
            command.add(screenshots.toAbsolutePath().toString());
        }
        Process child = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        if (!child.waitFor(25, TimeUnit.SECONDS)) {
            child.destroyForcibly();
            throw new AssertionError("The independent Java process did not exit.");
        }
        equal("Restart verification process exit code", 0, child.exitValue());
        equal("Reopened table confirmation", "Verified two saved records, including the updated values and deleted row absence.",
                Files.readString(log).lines().filter(line -> line.startsWith("Verified two saved records")).findFirst().orElse(""));
    }

    private static void verifyReopening() throws Exception {
        StudentRecordsApp.main(new String[0]);
        onEdt(() -> {
            JFrame login = window("loginFrame");
            equal("Sign-in button after restart", "Sign in", component(login, "signIn", JButton.class).getText());
            signIn(login, "admin", PASSWORD);
            JFrame records = window("recordsFrame");
            assertRolls(records, UPDATED.roll(), MIRA.roll());
            assertRow(table(records), 0, UPDATED);
            assertRow(table(records), 1, MIRA);
            capture(records, "T26.png");
            System.out.println("Verified two saved records, including the updated values and deleted row absence.");
            return null;
        });
    }

    private static void storageFailure(Path database) throws Exception {
        RecordsFrame frame = new RecordsFrame(new StudentStore(database), () -> { });
        if (screenshots != null) {
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        }
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DROP TABLE students");
        }
        fill(frame, ASHA, true);
        System.out.println("T27 expected diagnostic follows for the isolated database failure.");
        click(frame, "add");
        status(frame, "recordStatus", "The student could not be saved. Try again.");
        equal("Roll number retained in the editor", ASHA.roll(), text(frame, "roll").getText());
        equal("Visible student rows", 0, table(frame).getRowCount());
        capture(frame, "T27.png");
        frame.dispose();
    }

    private static void capture(JFrame frame, String filename) throws Exception {
        if (screenshots == null) {
            return;
        }
        frame.validate();
        Container content = frame.getContentPane();
        BufferedImage screenshot = new BufferedImage(content.getWidth(), content.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = screenshot.createGraphics();
        try {
            content.paint(graphics);
        } finally {
            graphics.dispose();
        }
        ImageIO.write(screenshot, "png", screenshots.resolve(filename).toFile());
    }

    private static void answerDelete(JFrame frame, String answer) {
        boolean[] clicked = {false};
        int[] polls = {0};
        Timer timer = new Timer(100, null);
        timer.addActionListener(event -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof JDialog dialog && dialog.isShowing() && "Delete student".equals(dialog.getTitle())) {
                    JButton button = findComponent(dialog, JButton.class, candidate -> answer.equals(candidate.getText()));
                    if (button != null) {
                        timer.stop();
                        clicked[0] = true;
                        button.doClick(0);
                        return;
                    }
                    if (++polls[0] == 30) {
                        timer.stop();
                        dialog.dispose();
                    }
                }
            }
        });
        timer.start();
        try {
            click(frame, "delete");
        } finally {
            timer.stop();
        }
        equal("Test selected the dialog action " + answer, true, clicked[0]);
    }

    private static void submitSetup(JFrame frame, String password, String confirmation) {
        component(frame, "password", JPasswordField.class).setText(password);
        component(frame, "confirmation", JPasswordField.class).setText(confirmation);
        click(frame, "signIn");
    }

    private static void signIn(JFrame frame, String username, String password) {
        text(frame, "username").setText(username);
        component(frame, "password", JPasswordField.class).setText(password);
        click(frame, "signIn");
    }

    private static void fill(JFrame frame, Student student, boolean selectGender) {
        text(frame, "roll").setText(student.roll());
        text(frame, "studentName").setText(student.name());
        component(frame, "course", JComboBox.class).getEditor().setItem(student.course());
        text(frame, "year").setText(Integer.toString(student.year()));
        text(frame, "email").setText(student.email());
        text(frame, "phone").setText(student.phone());
        if (selectGender) {
            component(frame, "gender" + student.gender(), JRadioButton.class).setSelected(true);
        }
    }

    private static void find(JFrame frame, String field, String query) {
        component(frame, "searchField", JComboBox.class).setSelectedItem(field);
        text(frame, "searchText").setText(query);
        click(frame, "search");
    }

    private static void select(JFrame frame, String roll) {
        JTable table = table(frame);
        for (int row = 0; row < table.getRowCount(); row++) {
            if (roll.equals(table.getValueAt(row, 0))) {
                table.setRowSelectionInterval(row, row);
                return;
            }
        }
        throw new AssertionError("Row not found for " + roll);
    }

    private static void assertRow(JTable table, int row, Student student) {
        Object[] expected = {student.roll(), student.name(), student.course(), student.year(), student.email(),
                student.phone(), student.gender()};
        for (int column = 0; column < expected.length; column++) {
            equal("Row " + (row + 1) + " / " + COLUMNS[column], expected[column], table.getValueAt(row, column));
        }
    }

    private static void assertRolls(JFrame frame, String... rolls) {
        JTable table = table(frame);
        String[] actual = new String[table.getRowCount()];
        for (int row = 0; row < actual.length; row++) {
            actual[row] = (String) table.getValueAt(row, 0);
        }
        equal("Displayed roll numbers in order", Arrays.toString(rolls), Arrays.toString(actual));
    }

    private static void status(JFrame frame, String name, String expected) {
        String observed = label(frame, name).getText().replace("<html>", "").replace("</html>", "");
        equal("On-screen message", expected, observed);
    }

    private static JLabel label(JFrame frame, String name) { return component(frame, name, JLabel.class); }
    private static JTable table(JFrame frame) { return component(frame, "students", JTable.class); }
    private static JTextField text(JFrame frame, String name) { return component(frame, name, JTextField.class); }
    private static void click(JFrame frame, String name) { component(frame, name, JButton.class).doClick(0); }

    private static JFrame window(String name) {
        JFrame frame = visibleWindow(name);
        if (frame == null) {
            throw new AssertionError("Missing window: " + name);
        }
        return frame;
    }

    private static JFrame visibleWindow(String name) {
        for (Window window : Window.getWindows()) {
            if (window instanceof JFrame frame && frame.isShowing() && name.equals(frame.getName())) {
                return frame;
            }
        }
        return null;
    }

    private static <T extends Component> T component(Container parent, String name, Class<T> type) {
        T result = findComponent(parent, type, candidate -> name.equals(candidate.getName()));
        if (result == null) {
            throw new AssertionError("Missing component: " + name);
        }
        return result;
    }

    private static <T extends Component> T findComponent(Component node, Class<T> type,
                                                         java.util.function.Predicate<T> matches) {
        if (type.isInstance(node) && matches.test(type.cast(node))) {
            return type.cast(node);
        }
        if (node instanceof Container container) {
            for (Component child : container.getComponents()) {
                T result = findComponent(child, type, matches);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private static <T> T onEdt(Callable<T> work) throws Exception {
        FutureTask<T> task = new FutureTask<>(work);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    private static void test(String id, String description, Check check) {
        total++;
        observations.clear();
        String failure = "";
        try {
            check.run();
            passed++;
            System.out.println("PASS " + id + " | " + description);
        } catch (Exception | AssertionError error) {
            failure = error.toString();
            System.out.println("FAIL " + id + " | " + description + " | " + error);
        }
        results.add(new CaseResult(id, description, failure.isEmpty(), List.copyOf(observations), failure));
        if (screenshots != null && SwingUtilities.isEventDispatchThread()
                && !Files.isRegularFile(screenshots.resolve(id + ".png"))) {
            JFrame frame = visibleWindow("recordsFrame");
            if (frame == null) {
                frame = visibleWindow("loginFrame");
            }
            if (frame != null) {
                try {
                    capture(frame, id + ".png");
                } catch (Exception error) {
                    StudentRecordsApp.reportError(error);
                }
            }
        }
    }

    private static void equal(String item, Object expected, Object observed) {
        observations.add(new Observation(item, display(expected), display(observed)));
        if (!java.util.Objects.equals(expected, observed)) {
            throw new AssertionError("Expected <" + expected + ">, got <" + observed + ">");
        }
    }

    private static String display(Object value) {
        String text = String.valueOf(value);
        return text.isEmpty() ? "(empty)" : text;
    }

    @FunctionalInterface
    private interface Check { void run() throws Exception; }
}
