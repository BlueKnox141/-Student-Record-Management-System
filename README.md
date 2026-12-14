# Student Record Management System

Java Swing desktop application for Academy of Technology’s PCC-CS503 CA3 assessment. It uses a local SQLite database through JDBC.

## Run the application

1. Extract the entire ZIP into one folder. Keep `StudentRecords.jar` and the `lib` folder together.
2. Use Java 17 or later. On Windows, double-click `run.cmd`. It checks the project's `.runtime` directory, `JAVA_HOME`, and the PATH for Java. On macOS or Linux, run `sh run.sh` from a desktop session. You can also run `java -jar StudentRecords.jar`.
3. On first launch, set a password of 8 to 128 characters for `admin`, then sign in. Keep a copy of the password in a secure place. Later launches start on the sign-in screen.

## Work with student records

- Complete the form and choose **Add student**. You can type a course name or choose one from the list.
- Select a row to edit its values, then choose **Update**. **Clear form** returns the form to add mode.
- Select a row and choose **Delete**, then confirm. Use **Cancel** to keep the record.
- Choose **Roll Number**, **Name** or **Course**, enter a search term and choose **Search**. Matches are case-insensitive and can be partial. **Show all** restores the complete directory. Click column headers to sort.

The required fields are Roll Number, Name, Course, Academic Year, Email Address, Phone Number and Gender. Use up to 24 letters, digits or hyphens for a roll number, beginning with a letter or digit. Roll numbers are stored in uppercase and must be unique. Enter a four-digit year from 1900 to 2199, a valid email address and a 10-digit phone number.

The database is saved as `.student-records/students.db` inside your OS user home directory. Back up that file while the app is closed to retain both the records and administrator setup. The packaged app starts with an empty directory on a fresh user profile.

## Rebuild and rerun tests

Use JDK 17 or later. Set `JAVA_HOME` to the JDK directory, or put `java`, `javac`, and `jar` on your PATH.

| Platform | Build | Build and run tests |
| --- | --- | --- |
| Windows | `build.cmd` | `build.cmd test` |
| macOS or Linux | `sh build.sh` | `sh build.sh test` |

The tests open Swing windows and use isolated databases. Run them from a graphical desktop session. `test-results.txt` is the test output captured when this package was built.

To see each expected and observed result in Swing, open `Run-Assessment-Tests.cmd` on Windows. The [interface screenshots](screenshots/interfaces) show the main workflows, and the [test screenshots](screenshots/tests) show the individual case outputs using fictional records.

The SQLite JDBC dependency is bundled in `lib`. Its Apache 2.0 license and the original driver license are included inside the dependency JAR under `META-INF/maven/org.xerial/sqlite-jdbc/`.
