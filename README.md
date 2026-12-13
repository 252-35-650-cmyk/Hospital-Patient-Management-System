# Hospital Patient Management System

A simple desktop app made with Java Swing to manage patient records.

## Features
- Add, update, discharge and delete patients
- Search across all columns (press Enter)
- Click a column header to sort
- Input checks (empty fields, age, duplicate ID)
- Total patient count
- Records are saved to `patients.csv`

## How to run
You need JDK 8 or newer.

**Eclipse:** File > Import > General > Existing Projects into Workspace, pick this project, then run `HospitalFrame.java` as a Java Application.

**Terminal:**

    javac -d bin src/hospital/*.java
    java -cp bin hospital.HospitalFrame

## Project structure
- `FileHandler.java` saving and loading
- `HospitalFrame.java` the window, button actions and main method
