package studentrecords;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.sqlite.SQLiteErrorCode;
import org.sqlite.SQLiteException;

final class StudentStore {
    record AdminSecret(byte[] salt, byte[] hash) { }

    private final String url;

    StudentStore(Path database) throws SQLException {
        url = "jdbc:sqlite:" + database.toAbsolutePath();
        try (Connection connection = open(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS administrators (
                        id INTEGER PRIMARY KEY CHECK (id = 1),
                        salt BLOB NOT NULL,
                        password_hash BLOB NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS students (
                        roll_number TEXT COLLATE NOCASE PRIMARY KEY NOT NULL,
                        name TEXT NOT NULL,
                        course TEXT NOT NULL,
                        academic_year INTEGER NOT NULL CHECK (academic_year BETWEEN 1900 AND 2199),
                        email TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        gender TEXT NOT NULL
                    )
                    """);
        }
    }

    private Connection open() throws SQLException {
        return DriverManager.getConnection(url);
    }

    AdminSecret adminSecret() throws SQLException {
        try (Connection connection = open();
             Statement statement = connection.createStatement();
             ResultSet row = statement.executeQuery("SELECT salt, password_hash FROM administrators WHERE id = 1")) {
            return row.next() ? new AdminSecret(row.getBytes(1), row.getBytes(2)) : null;
        }
    }

    boolean createAdmin(AdminSecret secret) throws SQLException {
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO administrators (id, salt, password_hash)
                VALUES (1, ?, ?) ON CONFLICT(id) DO NOTHING
                """)) {
            statement.setBytes(1, secret.salt());
            statement.setBytes(2, secret.hash());
            return statement.executeUpdate() == 1;
        }
    }

    List<Student> all() throws SQLException {
        List<Student> students = new ArrayList<>();
        try (Connection connection = open(); Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("""
                     SELECT roll_number, name, course, academic_year, email, phone, gender
                     FROM students ORDER BY roll_number COLLATE NOCASE
                     """)) {
            while (rows.next()) {
                students.add(new Student(rows.getString(1), rows.getString(2), rows.getString(3),
                        rows.getInt(4), rows.getString(5), rows.getString(6), rows.getString(7)));
            }
        }
        return students;
    }

    void insert(Student student) throws SQLException, DuplicateRollException {
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO students (roll_number, name, course, academic_year, email, phone, gender)
                VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT(roll_number) DO NOTHING
                """)) {
            bind(statement, student);
            if (statement.executeUpdate() == 0) {
                throw new DuplicateRollException(student.roll());
            }
        }
    }

    boolean update(String originalRoll, Student student) throws SQLException, DuplicateRollException {
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement("""
                UPDATE students
                SET roll_number = ?, name = ?, course = ?, academic_year = ?, email = ?, phone = ?, gender = ?
                WHERE roll_number = ?
                """)) {
            bind(statement, student);
            statement.setString(8, originalRoll);
            return statement.executeUpdate() == 1;
        } catch (SQLiteException error) {
            if (error.getResultCode() == SQLiteErrorCode.SQLITE_CONSTRAINT_PRIMARYKEY) {
                throw new DuplicateRollException(student.roll());
            }
            throw error;
        }
    }

    boolean delete(String roll) throws SQLException {
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM students WHERE roll_number = ?")) {
            statement.setString(1, roll);
            return statement.executeUpdate() == 1;
        }
    }

    private static void bind(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.roll());
        statement.setString(2, student.name());
        statement.setString(3, student.course());
        statement.setInt(4, student.year());
        statement.setString(5, student.email());
        statement.setString(6, student.phone());
        statement.setString(7, student.gender());
    }

    static final class DuplicateRollException extends Exception {
        DuplicateRollException(String roll) {
            super("Roll number " + roll + " already exists.");
        }
    }
}
