package studentrecords;

import java.util.Locale;
import java.util.regex.Pattern;

record Student(String roll, String name, String course, int year, String email, String phone, String gender) {
    private static final Pattern ROLL = Pattern.compile("[A-Z0-9][A-Z0-9-]{0,23}");
    private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{M}][\\p{L}\\p{M} .’'-]{0,79}");
    private static final Pattern EMAIL = Pattern.compile(
            "[A-Za-z0-9_+%-]+(?:\\.[A-Za-z0-9_+%-]+)*@"
            + "[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?"
            + "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)*\\.[A-Za-z]{2,63}");

    static Student fromForm(String roll, String name, String course, String year,
                            String email, String phone, String gender) {
        roll = roll.strip().toUpperCase(Locale.ROOT);
        name = name.strip();
        course = course.strip();
        year = year.strip();
        email = email.strip();
        phone = phone.strip();

        if (roll.isEmpty() || name.isEmpty() || course.isEmpty() || year.isEmpty()
                || email.isEmpty() || phone.isEmpty() || gender.isEmpty()) {
            throw new IllegalArgumentException("Complete all seven student fields.");
        }
        if (!ROLL.matcher(roll).matches()) {
            throw new IllegalArgumentException("Use up to 24 letters, digits or hyphens for roll number.");
        }
        if (!NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Enter a valid student name (up to 80 characters).");
        }
        if (course.length() > 80 || course.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Enter a course name of up to 80 characters.");
        }
        if (!year.matches("(?:19|20|21)[0-9]{2}")) {
            throw new IllegalArgumentException("Enter a four-digit academic year from 1900 to 2199.");
        }
        if (email.length() > 254 || !EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (!phone.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("Enter a 10-digit phone number.");
        }
        return new Student(roll, name, course, Integer.parseInt(year), email, phone, gender);
    }
}
