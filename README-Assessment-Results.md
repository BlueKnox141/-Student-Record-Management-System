# Student Records assessment results

Extract these files into the project folder containing `StudentRecords.jar` and `lib`. Double-click `Run-Assessment-Tests.cmd` on Windows. The launcher looks for the project's `.runtime` Java installation, then `JAVA_HOME`, then Java on the PATH. Java 17 or later is required.

Each launch runs all 27 checks against the packaged Swing application using fictional students and temporary SQLite databases. Select a case to read the values the tests expected and actually observed. **Open screenshot** shows the application state captured during that check.

The Java source for the runner and results window is in `qa-src`.
