package com.expensetracker;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.service.ExpenseService;
import com.expensetracker.storage.CsvExpenseRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Interactive command-line entry point.
 */
public class Main {

    private static final Path DATA_FILE = Path.of("data", "expenses.csv");

    private final ExpenseService service;
    private final Scanner scanner;

    public Main(ExpenseService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        try {
            ExpenseService service = new ExpenseService(new CsvExpenseRepository(DATA_FILE));
            new Main(service, new Scanner(System.in)).run();
        } catch (IOException e) {
            System.err.println("Could not load expenses: " + e.getMessage());
            System.exit(1);
        }
    }

    public void run() {
        System.out.println("=================================");
        System.out.println("        EXPENSE TRACKER");
        System.out.println("=================================");

        while (true) {
            printMenu();
            String choice = prompt("Choose an option");
            try {
                switch (choice) {
                    case "1" -> addExpense();
                    case "2" -> printExpenses(service.listAll());
                    case "3" -> filterByCategory();
                    case "4" -> monthlyReport();
                    case "5" -> categorySummary();
                    case "6" -> deleteExpense();
                    case "0" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option, try again.");
                }
            } catch (IOException e) {
                System.out.println("Error saving data: " + e.getMessage());
            } catch (IllegalArgumentException | DateTimeParseException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Add expense");
        System.out.println("2. List all expenses");
        System.out.println("3. Filter by category");
        System.out.println("4. Monthly report");
        System.out.println("5. Summary by category");
        System.out.println("6. Delete expense");
        System.out.println("0. Exit");
    }

    private void addExpense() throws IOException {
        String description = prompt("Description");
        BigDecimal amount = new BigDecimal(prompt("Amount"));
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        System.out.println("Categories: " + Arrays.toString(Category.values()));
        Category category = Category.fromString(prompt("Category"));
        String dateInput = prompt("Date (YYYY-MM-DD, blank for today)");
        LocalDate date = dateInput.isBlank() ? LocalDate.now() : LocalDate.parse(dateInput);

        Expense expense = service.add(description, amount, category, date);
        System.out.println("Added expense #" + expense.getId());
    }

    private void filterByCategory() {
        System.out.println("Categories: " + Arrays.toString(Category.values()));
        Category category = Category.fromString(prompt("Category"));
        printExpenses(service.listByCategory(category));
    }

    private void monthlyReport() {
        String input = prompt("Month (YYYY-MM, blank for current)");
        YearMonth month = input.isBlank() ? YearMonth.now() : YearMonth.parse(input);
        List<Expense> list = service.listByMonth(month);
        System.out.println("\nExpenses for " + month + ":");
        printExpenses(list);
        System.out.println("Total for " + month + ": " + service.totalForMonth(month));
    }

    private void categorySummary() {
        Map<Category, BigDecimal> totals = service.totalsByCategory();
        if (totals.isEmpty()) {
            System.out.println("No expenses recorded yet.");
            return;
        }
        System.out.println("\nCategory        Total");
        System.out.println("---------------------------");
        totals.forEach((cat, total) ->
                System.out.printf("%-14s %10s%n", cat, total.toPlainString()));
        System.out.println("---------------------------");
        System.out.printf("%-14s %10s%n", "ALL", service.total().toPlainString());
    }

    private void deleteExpense() throws IOException {
        int id = Integer.parseInt(prompt("Expense ID to delete"));
        if (service.delete(id)) {
            System.out.println("Deleted expense #" + id);
        } else {
            System.out.println("No expense found with ID " + id);
        }
    }

    private void printExpenses(List<Expense> list) {
        if (list.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }
        System.out.printf("%-4s %-12s %-14s %10s  %s%n", "ID", "Date", "Category", "Amount", "Description");
        System.out.println("-".repeat(60));
        list.forEach(System.out::println);
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
    }
}
