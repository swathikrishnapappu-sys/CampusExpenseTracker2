# Campus Expense Tracker (Java + MySQL)

A console-based student expense tracker built with Core Java, JDBC, Maven and MySQL.

## Features
- Student registration and email-based login
- Add expenses with category, amount, description and date
- View and delete your own expenses
- Monthly total and category-wise spending report
- Set/update monthly category budgets and check remaining budget
- JDBC `PreparedStatement` usage and relational foreign keys

> This is a learning/demo login: it identifies a student by email and does not implement password authentication. Add password hashing before using it with real student data.

## Requirements
- JDK 21 (or update `pom.xml` compiler release to your installed JDK)
- MySQL Server 8+
- Eclipse IDE for Java Developers
- Maven (Eclipse's embedded Maven is fine)

## 1. Create the database
1. Open MySQL Workbench and connect to your local MySQL server.
2. Open `database/schema.sql`.
3. Execute the full script. It creates `campus_expense_tracker`, tables and default categories.

## 2. Configure the database connection
Open `src/main/java/com/campus/expensetracker/Database.java` and change:
- `YOUR_MYSQL_PASSWORD` to your MySQL root password.
- If needed, change the URL, username or password.

You can instead set environment variables:
- `CAMPUS_DB_URL`
- `CAMPUS_DB_USER`
- `CAMPUS_DB_PASSWORD`

Do not commit real credentials to a public GitHub repository.

## 3. Import into Eclipse
1. Extract the ZIP.
2. Eclipse: **File → Import → Maven → Existing Maven Projects**.
3. Browse to the extracted `CampusExpenseTracker` folder.
4. Select its `pom.xml` and click **Finish**.
5. Right-click project → **Maven → Update Project**.
6. Confirm Project Properties → Java Compiler uses Java 21.

## 4. Run
Run `src/main/java/com/campus/expensetracker/Main.java` → **Run As → Java Application**.

Alternatively, from a terminal in the project folder:
```bash
mvn clean compile
mvn exec:java
```

## 5. Test the workflow
1. Register a student using name and email.
2. Add a Food expense, e.g. 120, description `Lunch`, date blank for today.
3. Add another expense.
4. View all expenses.
5. Open Monthly summary and enter the current month/year.
6. Set a category budget for Food.
7. Check category budget.
8. Delete an expense by its ID.

## Project structure
```text
CampusExpenseTracker/
├── database/schema.sql
├── src/main/java/com/campus/expensetracker/
│   ├── Main.java
│   ├── Database.java
│   ├── dao/
│   │   ├── StudentDao.java
│   │   ├── CategoryDao.java
│   │   ├── ExpenseDao.java
│   │   └── BudgetDao.java
│   └── model/
│       ├── Category.java
│       └── Expense.java
├── pom.xml
└── README.md
```

## Database relationships
- One student can record many expenses.
- One category can classify many expenses.
- One student can configure a budget per category per month.
- Expenses and budgets reference students/categories through foreign keys.

## Troubleshooting
- `Access denied`: verify username/password in `Database.java`.
- `Unknown database`: run `database/schema.sql` in Workbench.
- `Communications link failure`: start MySQL Server and verify port 3306.
- Maven dependency error: right-click project → Maven → Update Project; check internet access.
- `UnsupportedClassVersionError`: run with JDK 21 or align the Maven compiler release with your installed JDK.
