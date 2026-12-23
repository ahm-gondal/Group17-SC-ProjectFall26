# University Scholarship Management System

CS 322 Software Construction, Fall 2026, Quaid-i-Azam University
Group 17 | Instructor: Dr. Onaiza Maqbool

## Team

| Member | Roll No | Part |
|---|---|---|
| Ahmed Hassaan Gondal (Team Lead) | 04072313022 | Shared base, Student side (UC-01 to UC-04) |
| Muhammad Arslan | 04072113004 | Admin side (UC-05 to UC-09) |

## Branches

| Branch | What it has |
|---|---|
| `main` | Shared base: Main, ScreenNavigator, BaseFrame, Login, Main screen, Observer, domain classes, DBFacade, database script |
| `ahmed` | Ahmed's portion: Student side screens and ApplicationController |
| `arslan` | Arslan's portion: Admin side screens and their controllers |

## Architecture

Three layers, with MVC inside:

- `src/presentation`: Swing screens (View). ScreenNavigator is a Facade, ScreenEventManager and ScreenObserver are the Observer pattern.
- `src/domain`: controllers (Controller) and domain classes (Model).
- `src/technicalservices`: DBFacade, the only class with SQL. It connects to MySQL through JDBC.

## How to run

1. Start Apache and MySQL in XAMPP.
2. Import `database/scholarship_db.sql` in phpMyAdmin.
3. Open the folder in VS Code and run `src/presentation/Main.java`.

Test logins: admin / admin12345, Student 04072313050 / ali12345.
