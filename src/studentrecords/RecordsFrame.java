package studentrecords;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

final class RecordsFrame extends JFrame {
    private static final String[] COURSES = {"B.Tech - CSE", "B.Tech - ECE", "B.Tech - EE", "B.Tech - ME", "BCA", "MCA"};
    private static final String[] SEARCH_FIELDS = {"Roll Number", "Name", "Course"};
    private static final Color STRIPE = new Color(0xF6F9FB);

    private final StudentStore store;
    private final StudentTableModel model = new StudentTableModel();
    private final TableRowSorter<StudentTableModel> sorter = new TableRowSorter<>(model);
    private final JTable table = new JTable(model) {
        @Override public boolean getScrollableTracksViewportWidth() {
            return getParent() instanceof JViewport viewport && viewport.getWidth() >= getPreferredSize().width;
        }
    };
    private final JTextField roll = new JTextField();
    private final JTextField name = new JTextField();
    private final JComboBox<String> course = new JComboBox<>(COURSES);
    private final JTextField year = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField phone = new JTextField();
    private final ButtonGroup gender = new ButtonGroup();
    private final JRadioButton[] genderOptions = {
        new JRadioButton("Female"), new JRadioButton("Male"), new JRadioButton("Other")
    };
    private final JComboBox<String> searchField = new JComboBox<>(SEARCH_FIELDS);
    private final JTextField search = new JTextField();
    private final JLabel status = Theme.feedback("recordStatus");
    private final JLabel count = Theme.label(" ", 12, Font.PLAIN, Theme.MUTED);
    private final JLabel formTitle = Theme.label("Student form", 20, Font.BOLD, Theme.INK);
    private final JButton add = Theme.button("Add student", "add", Theme.TEAL, Theme.WHITE, Theme.TEAL);
    private final JButton update = Theme.button("Update", "update", Theme.WHITE, Theme.TEAL, Theme.LINE);
    private final JButton delete = Theme.button("Delete", "delete", Theme.WHITE, Theme.RED, Theme.LINE);
    private String selectedRoll;

    RecordsFrame(StudentStore store, Runnable onLogout) throws SQLException {
        super("Student Record Management System");
        this.store = store;
        setName("recordsFrame");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(940, 720));
        setSize(1300, 745);
        setLayout(new BorderLayout());
        add(header(onLogout), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setBorder(BorderFactory.createEmptyBorder(18, 20, 20, 20));
        body.add(editor(), BorderLayout.WEST);
        body.add(directory(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        resetEditor();
        reload();
    }

    private JPanel header(Runnable onLogout) {
        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(Theme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 23, 16, 23));
        JPanel heading = Theme.clearPanel();
        heading.setLayout(new GridLayout(2, 1, 0, 1));
        heading.add(Theme.label("Student Record Management System", 24, Font.BOLD, Theme.WHITE));
        heading.add(Theme.label("Academy of Technology", 13, Font.PLAIN, Theme.SOFT_BLUE));
        JButton logout = Theme.button("Sign out", "signOut", Theme.NAVY, Theme.WHITE, Theme.NAVY_BORDER);
        logout.addActionListener(event -> onLogout.run());
        JPanel action = Theme.clearPanel();
        action.setLayout(new GridBagLayout());
        action.add(logout);
        header.add(heading, BorderLayout.CENTER);
        header.add(action, BorderLayout.EAST);
        return header;
    }

    private JPanel editor() {
        JPanel card = Theme.card();
        card.setPreferredSize(new Dimension(336, 570));
        card.setLayout(new BorderLayout());
        JPanel fields = Theme.clearPanel();
        fields.setLayout(new GridBagLayout());
        GridBagConstraints cell = new GridBagConstraints();
        cell.gridx = 0;
        cell.weightx = 1;
        cell.anchor = GridBagConstraints.WEST;
        cell.fill = GridBagConstraints.HORIZONTAL;

        formTitle.setName("formTitle");
        addLine(fields, formTitle, cell, 12);
        Theme.field(roll, "roll");
        Theme.field(name, "studentName");
        Theme.field(course, "course");
        course.setEditable(true);
        JComponent courseEditor = (JComponent) course.getEditor().getEditorComponent();
        courseEditor.setFont(Theme.font(Font.PLAIN, 13));
        Theme.field(year, "year");
        Theme.field(email, "email");
        Theme.field(phone, "phone");
        year.setToolTipText("Enter a four-digit year, for example 2026");
        phone.setToolTipText("10 digits");

        addField(fields, "Roll Number", roll, cell);
        addField(fields, "Name", name, cell);
        addField(fields, "Course", course, cell);
        addField(fields, "Academic Year", year, cell);
        addField(fields, "Email Address", email, cell);
        addField(fields, "Phone Number", phone, cell);

        JPanel choices = Theme.clearPanel();
        choices.setLayout(new FlowLayout(FlowLayout.LEADING, 9, 0));
        for (JRadioButton option : genderOptions) {
            option.setName("gender" + option.getText());
            option.setActionCommand(option.getText());
            option.setForeground(Theme.INK);
            option.setOpaque(false);
            gender.add(option);
            choices.add(option);
        }
        addField(fields, "Gender", choices, cell);

        JButton clear = Theme.button("Clear form", "clear", Theme.WHITE, Theme.INK, Theme.LINE);
        add.addActionListener(event -> save(false));
        update.addActionListener(event -> save(true));
        delete.addActionListener(event -> delete());
        clear.addActionListener(event -> {
            resetEditor();
            Theme.tell(status, "", false);
            roll.requestFocusInWindow();
        });
        JPanel actions = Theme.clearPanel();
        actions.setLayout(new GridLayout(2, 2, 8, 7));
        actions.add(add);
        actions.add(update);
        actions.add(clear);
        actions.add(delete);
        addLine(fields, actions, cell, 8);
        addLine(fields, status, cell, 0);
        card.add(fields, BorderLayout.NORTH);
        return card;
    }

    private void addField(JPanel fields, String text, JComponent input, GridBagConstraints cell) {
        JLabel label = Theme.label(text, 12, Font.BOLD, Theme.INK);
        label.setLabelFor(input);
        addLine(fields, label, cell, 3);
        addLine(fields, input, cell, 7);
    }

    private void addLine(JPanel fields, JComponent component, GridBagConstraints cell, int after) {
        cell.gridy = fields.getComponentCount();
        cell.insets = new Insets(0, 0, after, 0);
        fields.add(component, cell);
    }

    private JPanel directory() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 11));
        JPanel heading = Theme.clearPanel();
        heading.setLayout(new BorderLayout(0, 12));
        heading.add(Theme.label("Student records", 20, Font.BOLD, Theme.INK), BorderLayout.NORTH);
        heading.add(searchBar(), BorderLayout.SOUTH);
        card.add(heading, BorderLayout.NORTH);

        configureTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Theme.WHITE);
        scroll.setWheelScrollingEnabled(true);
        card.add(scroll, BorderLayout.CENTER);
        count.setName("recordCount");
        card.add(count, BorderLayout.SOUTH);
        return card;
    }

    private JPanel searchBar() {
        JPanel bar = Theme.clearPanel();
        bar.setLayout(new BorderLayout(8, 0));
        JPanel filter = Theme.clearPanel();
        filter.setLayout(new BorderLayout(7, 0));
        JLabel by = Theme.label("Search by", 12, Font.BOLD, Theme.INK);
        by.setLabelFor(searchField);
        Theme.field(searchField, "searchField");
        Theme.field(search, "searchText");
        search.getAccessibleContext().setAccessibleName("Search query");
        filter.add(by, BorderLayout.WEST);
        filter.add(searchField, BorderLayout.EAST);
        bar.add(filter, BorderLayout.WEST);
        bar.add(search, BorderLayout.CENTER);

        JButton submit = Theme.button("Search", "search", Theme.TEAL, Theme.WHITE, Theme.TEAL);
        JButton all = Theme.button("Show all", "showAll", Theme.WHITE, Theme.INK, Theme.LINE);
        submit.addActionListener(event -> filter());
        search.addActionListener(event -> filter());
        all.addActionListener(event -> {
            resetEditor();
            Theme.tell(status, "", false);
            reloadAfterAction();
        });
        JPanel actions = Theme.clearPanel();
        actions.setLayout(new GridLayout(1, 2, 7, 0));
        actions.add(submit);
        actions.add(all);
        bar.add(actions, BorderLayout.EAST);
        return bar;
    }

    private void configureTable() {
        table.setName("students");
        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setForeground(Theme.INK);
        table.setBackground(Theme.WHITE);
        table.setSelectionBackground(Theme.TEAL_LIGHT);
        table.setSelectionForeground(Theme.INK);
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.getAccessibleContext().setAccessibleName("Student records");

        DefaultTableCellRenderer cells = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable view, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                super.getTableCellRendererComponent(view, value, selected, focus, row, column);
                setBackground(selected ? Theme.TEAL_LIGHT : row % 2 == 0 ? Theme.WHITE : STRIPE);
                setBorder(BorderFactory.createCompoundBorder(getBorder(), BorderFactory.createEmptyBorder(0, 8, 0, 7)));
                setToolTipText(String.valueOf(value));
                return this;
            }
        };
        table.setDefaultRenderer(String.class, cells);
        table.setDefaultRenderer(Integer.class, cells);

        JTableHeader headings = table.getTableHeader();
        headings.setReorderingAllowed(false);
        headings.setBackground(Theme.NAVY);
        headings.setForeground(Theme.WHITE);
        headings.setFont(Theme.font(Font.BOLD, 12));
        headings.setPreferredSize(new Dimension(0, 34));
        int[] widths = {101, 134, 99, 106, 204, 115, 77};
        for (int index = 0; index < widths.length; index++) {
            table.getColumnModel().getColumn(index).setPreferredWidth(widths[index]);
        }
        table.getSelectionModel().addListSelectionListener(event -> {
            int row = table.getSelectedRow();
            if (!event.getValueIsAdjusting() && row >= 0) {
                select(model.studentAt(table.convertRowIndexToModel(row)));
            }
        });
    }

    private void select(Student student) {
        selectedRoll = student.roll();
        roll.setText(student.roll());
        name.setText(student.name());
        course.setSelectedItem(student.course());
        year.setText(Integer.toString(student.year()));
        email.setText(student.email());
        phone.setText(student.phone());
        for (JRadioButton option : genderOptions) {
            option.setSelected(option.getText().equals(student.gender()));
        }
        selectionState();
        Theme.tell(status, "", false);
    }

    private void resetEditor() {
        table.clearSelection();
        selectedRoll = null;
        roll.setText("");
        name.setText("");
        course.setSelectedItem("");
        course.getEditor().setItem("");
        year.setText("");
        email.setText("");
        phone.setText("");
        gender.clearSelection();
        selectionState();
    }

    private void selectionState() {
        boolean editing = selectedRoll != null;
        formTitle.setText(editing ? "Edit student" : "Student form");
        add.setEnabled(!editing);
        update.setEnabled(editing);
        delete.setEnabled(editing);
    }

    private void reload() throws SQLException {
        model.replace(store.all());
        search.setText("");
        sorter.setRowFilter(null);
        showCount();
    }

    private void reloadAfterAction() {
        try {
            reload();
        } catch (SQLException error) {
            StudentRecordsApp.reportError(error);
            count.setText("Records could not be refreshed. Use Show all to retry.");
        }
    }

    private void filter() {
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        int column = searchField.getSelectedIndex();
        resetEditor();
        Theme.tell(status, "", false);
        sorter.setRowFilter(query.isEmpty() ? null : new RowFilter<>() {
            @Override public boolean include(Entry<? extends StudentTableModel, ? extends Integer> row) {
                return row.getStringValue(column).toLowerCase(Locale.ROOT).contains(query);
            }
        });
        showCount();
    }

    private void showCount() {
        int displayed = table.getRowCount();
        int total = model.getRowCount();
        if (displayed == 0) {
            count.setText(sorter.getRowFilter() == null ? "No student records yet." : "No matching students.");
        } else {
            count.setText(displayed == total ? total + (total == 1 ? " student" : " students")
                    : displayed + " of " + total + " students");
        }
    }

    private void save(boolean editing) {
        try {
            Student student = Student.fromForm(roll.getText(), name.getText(),
                    course.getEditor().getItem().toString(), year.getText(), email.getText(), phone.getText(),
                    gender.getSelection() == null ? "" : gender.getSelection().getActionCommand());
            if (editing && !store.update(selectedRoll, student)) {
                missingRecord();
                return;
            }
            if (!editing) {
                store.insert(student);
            }
            resetEditor();
            reloadAfterAction();
            Theme.tell(status, "Student " + student.roll() + (editing ? " updated." : " added."), false);
        } catch (IllegalArgumentException | StudentStore.DuplicateRollException error) {
            Theme.tell(status, error.getMessage(), true);
        } catch (SQLException error) {
            StudentRecordsApp.reportError(error);
            Theme.tell(status, "The student could not be saved. Try again.", true);
        }
    }

    private void delete() {
        String target = selectedRoll;
        int decision = JOptionPane.showOptionDialog(this, "Delete student " + target + "?", "Delete student",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, new String[]{"Delete", "Cancel"}, "Cancel");
        if (decision != 0) {
            Theme.tell(status, "Deletion canceled.", false);
            return;
        }
        try {
            if (!store.delete(target)) {
                missingRecord();
                return;
            }
            resetEditor();
            reloadAfterAction();
            Theme.tell(status, "Student " + target + " deleted.", false);
        } catch (SQLException error) {
            StudentRecordsApp.reportError(error);
            Theme.tell(status, "The student could not be deleted. Try again.", true);
        }
    }

    private void missingRecord() {
        resetEditor();
        reloadAfterAction();
        Theme.tell(status, "The selected student no longer exists.", true);
    }
}
