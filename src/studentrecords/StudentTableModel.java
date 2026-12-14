package studentrecords;

import java.util.List;
import javax.swing.table.AbstractTableModel;

final class StudentTableModel extends AbstractTableModel {
    private static final String[] HEADINGS = {
        "Roll Number", "Name", "Course", "Academic Year", "Email Address", "Phone Number", "Gender"
    };
    private List<Student> students = List.of();

    @Override public int getRowCount() { return students.size(); }
    @Override public int getColumnCount() { return HEADINGS.length; }
    @Override public String getColumnName(int column) { return HEADINGS[column]; }
    @Override public Class<?> getColumnClass(int column) { return column == 3 ? Integer.class : String.class; }

    @Override
    public Object getValueAt(int row, int column) {
        Student student = studentAt(row);
        return switch (column) {
            case 0 -> student.roll();
            case 1 -> student.name();
            case 2 -> student.course();
            case 3 -> student.year();
            case 4 -> student.email();
            case 5 -> student.phone();
            case 6 -> student.gender();
            default -> throw new IndexOutOfBoundsException(column);
        };
    }

    Student studentAt(int row) {
        return students.get(row);
    }

    void replace(List<Student> records) {
        students = List.copyOf(records);
        fireTableDataChanged();
    }
}
