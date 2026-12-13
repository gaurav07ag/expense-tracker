package com.expensetracker.storage;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores expenses in a simple CSV file:
 * id,date,category,amount,description
 */
public class CsvExpenseRepository implements ExpenseRepository {

    private static final String HEADER = "id,date,category,amount,description";

    private final Path file;

    public CsvExpenseRepository(Path file) {
        this.file = file;
    }

    @Override
    public List<Expense> loadAll() throws IOException {
        List<Expense> expenses = new ArrayList<>();
        if (!Files.exists(file)) {
            return expenses;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.equals(HEADER)) continue;
                if (line.isBlank()) continue;
                expenses.add(parseLine(line, lineNumber));
            }
        }
        return expenses;
    }

    @Override
    public void saveAll(List<Expense> expenses) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            for (Expense e : expenses) {
                writer.write(String.join(",",
                        String.valueOf(e.getId()),
                        e.getDate().toString(),
                        e.getCategory().name(),
                        e.getAmount().toPlainString(),
                        escape(e.getDescription())));
                writer.newLine();
            }
        }
    }

    private Expense parseLine(String line, int lineNumber) throws IOException {
        // Split into at most 5 parts so the description may contain commas.
        String[] parts = line.split(",", 5);
        if (parts.length != 5) {
            throw new IOException("Malformed line " + lineNumber + ": " + line);
        }
        try {
            return new Expense(
                    Integer.parseInt(parts[0]),
                    unescape(parts[4]),
                    new BigDecimal(parts[3]),
                    Category.fromString(parts[2]),
                    LocalDate.parse(parts[1]));
        } catch (RuntimeException ex) {
            throw new IOException("Invalid data on line " + lineNumber + ": " + ex.getMessage(), ex);
        }
    }

    private static String escape(String text) {
        return text.replace("\n", " ").replace("\r", " ");
    }

    private static String unescape(String text) {
        return text;
    }
}
