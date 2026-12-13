# Expense Tracker (Java)

A command-line personal expense tracker written in Java 17. Record your daily spending, filter it by category or month, and see where your money goes. Data is saved to a CSV file so it persists between runs.

## Features

- Add expenses with description, amount, category and date
- List all expenses (newest first)
- Filter expenses by category
- Monthly report with total spending
- Summary of spending per category
- Delete expenses by ID
- Automatic saving to `data/expenses.csv`
- Input validation (no negative amounts, empty descriptions, bad dates)
- Unit tests with JUnit 5

## Tech stack

- Java 17
- Maven
- JUnit 5

## Project structure

```
expense-tracker/
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/expensetracker/
    │   ├── Main.java                       # CLI menu
    │   ├── model/
    │   │   ├── Category.java               # Spending categories
    │   │   └── Expense.java                # Expense entity
    │   ├── service/
    │   │   └── ExpenseService.java         # Business logic & reports
    │   └── storage/
    │       ├── ExpenseRepository.java      # Storage interface
    │       └── CsvExpenseRepository.java   # CSV file implementation
    └── test/java/com/expensetracker/service/
        └── ExpenseServiceTest.java
```

## Getting started

### Prerequisites

- JDK 17 or newer
- Maven 3.8+

### Build and run tests

```bash
mvn clean package
```

### Run the app

```bash
java -jar target/expense-tracker-1.0.0.jar
```

### Run without Maven

```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
java -cp out com.expensetracker.Main
```

## Example session

```
=================================
        EXPENSE TRACKER
=================================

1. Add expense
2. List all expenses
3. Filter by category
4. Monthly report
5. Summary by category
6. Delete expense
0. Exit
Choose an option: 1
Description: Lunch with friends
Amount: 450
Categories: [FOOD, TRANSPORT, SHOPPING, BILLS, ENTERTAINMENT, HEALTH, EDUCATION, OTHER]
Category: food
Date (YYYY-MM-DD, blank for today):
Added expense #1
```

## Design notes

- **Layered design:** model → storage → service → CLI, so the storage can be swapped (e.g. for a database) by implementing `ExpenseRepository`.
- **`BigDecimal` for money** to avoid floating-point rounding errors.
- **Immutable `Expense`** objects with validation in the constructor.

## Possible improvements

- Edit an existing expense
- Export reports to PDF or Excel
- Monthly budget limits with alerts
- Store data in SQLite/MySQL using JDBC
- JavaFX or Spring Boot web front end

## License

MIT
Author - Gaurav Singh
