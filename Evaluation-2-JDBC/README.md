# JanSetu - Smart Civic Issue Resolution System

Java console application to register, assign, track and resolve civic complaints.
Data is stored in MySQL using JDBC.

## Features
- Citizen: register, login, raise complaint, list and track own complaints, feedback.
- Officer: assigned complaints, start work, resolve, work orders.
- Admin: pages, reports, escalations, officer registration, database search, delete,
  CSV export/import, backup.
- Automatic officer assignment, priority detection and deadline escalation (24 hours).

## Architecture and data flow

```text
Main (menu, input)
  -> service (business rules)
      -> InMemory repositories (collections)
  -> Jdbc repositories (PreparedStatement) -> MySQL
```
At startup, rows are loaded from MySQL into collections. After every change the
collection is updated and the change is written to MySQL.

## Major modules
| Package | Work |
|---|---|
| `model`, `enums` | Data classes, inheritance (`User` -> `Citizen`, `Officer`, `Admin`) |
| `service` | Rules, notification thread, escalation |
| `repository` | Collections and JDBC CRUD |
| `thread` | Deadline monitor |
| `util` | JDBC connection, validation, generic `Page<T>`, file handling |
| `exception` | Custom checked exceptions |

## Database
| Table | Primary key | Links to |
|---|---|---|
| `users` | id | |
| `complaints` | id | users (citizen_id, officer_id) |
| `complaint_history` | complaint_id, seq | complaints (cascade delete) |
| `feedback` | complaint_id | complaints (cascade delete) |
| `work_orders` | id | complaints (cascade delete) |

## Setup
1. Install JDK 8 or later and MySQL 8. Start MySQL.
2. Download MySQL Connector/J and save it as `lib/mysql-connector-j.jar`.
3. Set your password. Command Prompt: `set JANSETU_DB_PASSWORD=your_password`
   (PowerShell: `$env:JANSETU_DB_PASSWORD="your_password"`).
4. Run `run.bat` (PowerShell: `.\run.bat`) from the project folder.

In an IDE: mark `src` as source folder, add the jar to the project libraries, set
`JANSETU_DB_PASSWORD` in the run configuration and run `com.jansetu.main.Main`.

Linux/Mac:
```bash
javac -d out -sourcepath src src/com/jansetu/main/Main.java
java -cp "out:lib/mysql-connector-j.jar" com.jansetu.main.Main
```
Optional variables: `JANSETU_DB_URL`, `JANSETU_DB_USER` (default `root`).

## Demo accounts
- Admin: `admin@jansetu.com` / `admin123`
- Officer (department D01): `officer@jansetu.com` / `officer123`

## Testing
```bat
javac -d out -sourcepath src test\TestRunner.java
java -cp "out;lib\mysql-connector-j.jar" TestRunner
```
Covers validation, password hashing, the generic page class and JDBC create, read,
update, delete and duplicate key. Result: `Passed: 7, Failed: 0`.

Test evidence so far was collected with MariaDB and its JDBC driver, not MySQL.

## Limitations
- Console application, for one running instance at a time.
- A new connection is opened for each operation (no connection pool).
- If a database save fails, the screen data can differ from MySQL until restart.
- CSV replaces commas inside text with `;`. Import needs the citizen to exist already,
  and imports only new complaints (they are assigned again).
- Passwords use unsalted SHA-256, which is enough for a demo but not for real systems.
