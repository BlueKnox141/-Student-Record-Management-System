package studentrecords;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public final class AssessmentResults {
    private static final int EXPECTED_CASES = 27;

    private final Path screenshots;
    private final JLabel selected = Theme.label(" ", 15, Font.BOLD, Theme.INK);
    private final JLabel preview = new JLabel();
    private final JTextArea observations = new JTextArea();
    private final JButton enlarge = Theme.button("Open screenshot", "openEvidence", Theme.WHITE, Theme.INK, Theme.LINE);
    private final JFrame frame = new JFrame("Student Records - Assessment Test Results");
    private BufferedImage selectedImage;

    private AssessmentResults(Path screenshots) {
        this.screenshots = screenshots;
    }

    public static void main(String[] args) throws Exception {
        Path evidence = Files.createTempDirectory("student-records-test-evidence-");
        String failure = "";
        try {
            AssessmentTest.main(new String[]{evidence.toString()});
        } catch (Exception | AssertionError error) {
            failure = error.toString();
            error.printStackTrace(System.err);
        }
        List<AssessmentTest.CaseResult> results = AssessmentTest.results();
        String runFailure = failure;
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new AssessmentResults(evidence).show(results, runFailure);
        });
    }

    private void show(List<AssessmentTest.CaseResult> results, String runFailure) {
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setMinimumSize(new Dimension(920, 620));
        frame.setSize(1230, 735);
        frame.setLocationRelativeTo(null);
        frame.add(header(results), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 14, 0));
        body.setBorder(BorderFactory.createEmptyBorder(13, 15, 12, 15));
        body.add(testList(results));
        body.add(details());
        frame.add(body, BorderLayout.CENTER);
        JLabel summary = Theme.label(runFailure.isEmpty()
                ? "Windows test run  |  Java " + Runtime.version()
                : "Test run ended with an error. Completed cases are shown above.",
                12, Font.PLAIN, runFailure.isEmpty() ? Theme.MUTED : Theme.RED);
        summary.setBorder(BorderFactory.createEmptyBorder(0, 16, 11, 16));
        frame.add(summary, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    private JPanel header(List<AssessmentTest.CaseResult> results) {
        JPanel header = new JPanel(new BorderLayout(12, 3));
        header.setBackground(Theme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(13, 16, 14, 16));
        header.add(Theme.label("Assessment test results", 25, Font.BOLD, Theme.WHITE), BorderLayout.CENTER);
        header.add(Theme.label("PCC-CS503  /  Student Record Management System", 13, Font.PLAIN, Theme.SOFT_BLUE),
                BorderLayout.SOUTH);
        long passed = results.stream().filter(AssessmentTest.CaseResult::passed).count();
        long failed = results.size() - passed;
        long missing = Math.max(0, EXPECTED_CASES - results.size());
        JLabel stats = Theme.label(passed + " passed   /   " + failed + " failed"
                + (missing == 0 ? "" : "   /   " + missing + " unrun"), 15, Font.BOLD, Theme.NAVY);
        stats.setBackground(failed == 0 && missing == 0 ? Theme.TEAL_LIGHT : new Color(0xF8E2E2));
        stats.setOpaque(true);
        stats.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        header.add(stats, BorderLayout.EAST);
        return header;
    }

    private JPanel testList(List<AssessmentTest.CaseResult> results) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 9));
        card.add(Theme.label("Test cases", 16, Font.BOLD, Theme.INK), BorderLayout.NORTH);
        JTable table = new JTable(new AbstractTableModel() {
            private final String[] headings = {"Case", "Scenario", "Result"};

            @Override public int getRowCount() { return results.size(); }
            @Override public int getColumnCount() { return headings.length; }
            @Override public String getColumnName(int column) { return headings[column]; }

            @Override public Object getValueAt(int row, int column) {
                AssessmentTest.CaseResult result = results.get(row);
                return switch (column) {
                    case 0 -> result.id();
                    case 1 -> result.name();
                    case 2 -> result.passed() ? "PASS" : "FAIL";
                    default -> throw new IndexOutOfBoundsException(column);
                };
            }
        });
        table.setName("testCases");
        table.getAccessibleContext().setAccessibleName("Assessment test cases");
        table.setFont(Theme.font(Font.PLAIN, 12));
        table.setRowHeight(25);
        table.setFillsViewportHeight(true);
        table.setShowGrid(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(Theme.NAVY);
        table.getTableHeader().setForeground(Theme.WHITE);
        table.getTableHeader().setFont(Theme.font(Font.BOLD, 12));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(54);
        table.getColumnModel().getColumn(2).setMaxWidth(60);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable grid, Object value, boolean chosen,
                                                                     boolean focus, int row, int column) {
                super.getTableCellRendererComponent(grid, value, chosen, focus, row, column);
                setBackground(chosen ? Theme.TEAL_LIGHT : row % 2 == 0 ? Theme.WHITE : Theme.CANVAS);
                setForeground(column == 2 ? ("PASS".equals(value) ? Theme.TEAL : Theme.RED) : Theme.INK);
                setFont(Theme.font(column == 1 ? Font.PLAIN : Font.BOLD, 12));
                setBorder(BorderFactory.createCompoundBorder(getBorder(), BorderFactory.createEmptyBorder(0, 6, 0, 4)));
                setToolTipText(String.valueOf(value));
                return this;
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        card.add(scroll, BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                showCase(results.get(table.getSelectedRow()));
            }
        });
        if (!results.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
        }
        return card;
    }

    private JPanel details() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 9));
        JPanel top = Theme.clearPanel();
        top.setLayout(new BorderLayout(0, 8));
        top.add(selected, BorderLayout.NORTH);
        preview.setPreferredSize(new Dimension(440, 215));
        preview.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        preview.setOpaque(true);
        preview.setBackground(Theme.CANVAS);
        preview.setHorizontalAlignment(JLabel.CENTER);
        top.add(preview, BorderLayout.CENTER);
        JPanel controls = Theme.clearPanel();
        controls.setLayout(new BorderLayout());
        controls.add(Theme.label("Expected and observed output", 13, Font.BOLD, Theme.INK), BorderLayout.WEST);
        enlarge.addActionListener(event -> openScreenshot());
        controls.add(enlarge, BorderLayout.EAST);
        top.add(controls, BorderLayout.SOUTH);
        card.add(top, BorderLayout.NORTH);

        observations.setEditable(false);
        observations.setLineWrap(true);
        observations.setWrapStyleWord(true);
        observations.setFont(Theme.font(Font.PLAIN, 13));
        observations.setForeground(Theme.INK);
        observations.setBorder(BorderFactory.createEmptyBorder(8, 9, 8, 9));
        JScrollPane scroll = new JScrollPane(observations);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void showCase(AssessmentTest.CaseResult test) {
        selected.setText("<html>" + test.id() + "  /  " + test.name() + "</html>");
        StringBuilder detail = new StringBuilder();
        if (!test.passed()) {
            detail.append(test.failure()).append("\n\n");
        }
        for (AssessmentTest.Observation item : test.observations()) {
            detail.append(item.item()).append('\n')
                    .append("Expected   ").append(item.expected()).append('\n')
                    .append("Observed   ").append(item.observed()).append("\n\n");
        }
        observations.setText(detail.toString());
        observations.setCaretPosition(0);
        selectedImage = readImage(screenshots.resolve(test.id() + ".png"));
        if (selectedImage == null) {
            preview.setIcon(null);
            preview.setText("Application screenshot unavailable for this case");
        } else {
            preview.setText(null);
            preview.setIcon(new ImageIcon(fit(selectedImage, 420, 212)));
            preview.getAccessibleContext().setAccessibleName("Application output for " + test.id());
        }
        enlarge.setEnabled(selectedImage != null);
    }

    private void openScreenshot() {
        if (selectedImage == null) {
            return;
        }
        Image image = fit(selectedImage, frame.getWidth() - 68, frame.getHeight() - 105);
        JOptionPane.showMessageDialog(frame, new JLabel(new ImageIcon(image)), "Application output",
                JOptionPane.PLAIN_MESSAGE);
    }

    private static BufferedImage readImage(Path path) {
        try {
            return Files.isRegularFile(path) ? ImageIO.read(path.toFile()) : null;
        } catch (IOException error) {
            StudentRecordsApp.reportError(error);
            return null;
        }
    }

    private static Image fit(BufferedImage image, int width, int height) {
        double scale = Math.min(1.0, Math.min(width / (double) image.getWidth(), height / (double) image.getHeight()));
        int fittedWidth = (int) (image.getWidth() * scale);
        int fittedHeight = (int) (image.getHeight() * scale);
        BufferedImage scaled = new BufferedImage(fittedWidth, fittedHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = scaled.createGraphics();
        graphics.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(image, 0, 0, fittedWidth, fittedHeight, null);
        graphics.dispose();
        return scaled;
    }
}
