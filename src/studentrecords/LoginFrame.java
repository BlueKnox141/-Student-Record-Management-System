package studentrecords;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

final class LoginFrame extends JFrame {
    @FunctionalInterface
    interface OnLogin {
        void open() throws SQLException;
    }

    private final Administrator administrator;
    private final OnLogin onLogin;
    private final JPanel form = Theme.card();
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField confirmation = new JPasswordField();
    private final JLabel status = Theme.feedback("loginStatus");
    private boolean setup;

    LoginFrame(Administrator administrator, OnLogin onLogin) throws SQLException {
        super("Student Record Management System");
        this.administrator = administrator;
        this.onLogin = onLogin;
        setup = !administrator.isConfigured();
        setName("loginFrame");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(780, 480));
        setSize(840, 500);

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(Theme.CANVAS);
        background.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(740, 398));
        card.add(brand(), BorderLayout.WEST);
        form.setLayout(new GridBagLayout());
        form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(20, 34, 20, 34)));
        card.add(form, BorderLayout.CENTER);
        background.add(card);
        setContentPane(background);
        Theme.field(username, "username");
        Theme.field(password, "password");
        Theme.field(confirmation, "confirmation");
        drawForm();
    }

    private JPanel brand() {
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(Theme.NAVY);
        background.setPreferredSize(new Dimension(303, 398));
        JPanel copy = Theme.clearPanel();
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel institution = Theme.label("ACADEMY OF TECHNOLOGY", 12, Font.BOLD, Theme.SOFT_BLUE);
        JLabel title = Theme.label("<html>Student Record<br>Management System</html>",
                27, Font.BOLD, Theme.WHITE);
        JLabel purpose = Theme.label("Administrator workspace", 14, Font.PLAIN, Theme.SOFT_BLUE);
        for (JComponent element : new JComponent[]{institution, title, purpose}) {
            Theme.alignLeft(element);
        }
        copy.add(institution);
        copy.add(Box.createVerticalStrut(20));
        copy.add(title);
        copy.add(Box.createVerticalStrut(17));
        copy.add(purpose);
        background.add(copy);
        return background;
    }

    private void drawForm() {
        form.removeAll();
        username.setText("admin");
        username.setEditable(!setup);
        username.setFocusable(!setup);
        password.setText("");
        confirmation.setText("");
        Theme.tell(status, "", false);

        GridBagConstraints cell = new GridBagConstraints();
        cell.gridx = 0;
        cell.weightx = 1;
        cell.fill = GridBagConstraints.HORIZONTAL;
        cell.anchor = GridBagConstraints.WEST;
        add(Theme.label(setup ? "Set up administrator" : "Administrator sign in", 23, Font.BOLD, Theme.INK),
                cell, 0, 5);
        add(Theme.label(setup ? "Choose a password of at least 8 characters." : "Sign in to manage student records.",
                13, Font.PLAIN, Theme.MUTED), cell, 0, 20);
        addField("Username", username, cell, 9);
        addField("Password", password, cell, 9);
        if (setup) {
            addField("Confirm password", confirmation, cell, 9);
        }
        JButton submit = Theme.button(setup ? "Create administrator" : "Sign in", "signIn",
                Theme.TEAL, Theme.WHITE, Theme.TEAL);
        submit.addActionListener(event -> submit());
        add(submit, cell, 6, 6);
        add(status, cell, 4, 0);
        getRootPane().setDefaultButton(submit);
        form.revalidate();
        form.repaint();
    }

    private void addField(String text, JComponent input, GridBagConstraints cell, int after) {
        JLabel label = Theme.label(text, 13, Font.BOLD, Theme.INK);
        label.setLabelFor(input);
        add(label, cell, 0, 4);
        add(input, cell, 0, after);
    }

    private void add(JComponent component, GridBagConstraints cell, int top, int bottom) {
        cell.insets = new Insets(top, 0, bottom, 0);
        cell.gridy = form.getComponentCount();
        form.add(component, cell);
    }

    private void submit() {
        char[] entered = password.getPassword();
        char[] repeated = confirmation.getPassword();
        try {
            if (setup) {
                if (!Arrays.equals(entered, repeated)) {
                    Theme.tell(status, "The passwords do not match.", true);
                    confirmation.requestFocusInWindow();
                    return;
                }
                boolean created = administrator.configure(entered);
                setup = false;
                drawForm();
                Theme.tell(status, created ? "Administrator created. You can now sign in."
                        : "An administrator already exists. Please sign in.", !created);
                password.requestFocusInWindow();
            } else if (administrator.authenticate(username.getText(), entered)) {
                password.setText("");
                onLogin.open();
            } else {
                password.setText("");
                Theme.tell(status, "Invalid username or password.", true);
                password.requestFocusInWindow();
            }
        } catch (IllegalArgumentException error) {
            Theme.tell(status, error.getMessage(), true);
        } catch (SQLException | GeneralSecurityException error) {
            StudentRecordsApp.reportError(error);
            Theme.tell(status, "Administrator access is unavailable. Try again.", true);
        } finally {
            Arrays.fill(entered, '\0');
            Arrays.fill(repeated, '\0');
        }
    }
}
