package com.expensetracker.service;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.storage.ExpenseRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Business logic for adding, removing and summarising expenses.
 */
public class ExpenseService {

    private final ExpenseRepository repository;
    private final List<Expense> expenses;
    private int nextId;

    public ExpenseService(ExpenseRepository repository) throws IOException {
        this.repository = repository;
        this.expenses = new ArrayList<>(repository.loadAll());
        this.nextId = expenses.stream().mapToInt(Expense::getId).max().orElse(0) + 1;
    }

    public Expense add(String description, BigDecimal amount, Category category, LocalDate date)
            throws IOException {
        Expense expense = new Expense(nextId, description, amount, category, date);
        expenses.add(expense);
        nextId++;
        repository.saveAll(expenses);
        return expense;
    }

    public boolean delete(int id) throws IOException {
        boolean removed = expenses.removeIf(e -> e.getId() == id);
        if (removed) {
            repository.saveAll(expenses);
        }
        return removed;
    }

    public Optional<Expense> findById(int id) {
        return expenses.stream().filter(e -> e.getId() == id).findFirst();
    }

    /** All expenses, newest first. */
    public List<Expense> listAll() {
        List<Expense> copy = new ArrayList<>(expenses);
        copy.sort(Comparator.comparing(Expense::getDate).reversed()
                .thenComparing(Expense::getId, Comparator.reverseOrder()));
        return Collections.unmodifiableList(copy);
    }

    public List<Expense> listByCategory(Category category) {
        return listAll().stream().filter(e -> e.getCategory() == category).toList();
    }

    public List<Expense> listByMonth(YearMonth month) {
        return listAll().stream().filter(e -> YearMonth.from(e.getDate()).equals(month)).toList();
    }

    public BigDecimal total() {
        return sum(expenses);
    }

    public BigDecimal totalForMonth(YearMonth month) {
        return sum(listByMonth(month));
    }

    /** Total spent per category, only including categories with spending. */
    public Map<Category, BigDecimal> totalsByCategory() {
        Map<Category, BigDecimal> totals = new EnumMap<>(Category.class);
        for (Expense e : expenses) {
            totals.merge(e.getCategory(), e.getAmount(), BigDecimal::add);
        }
        return totals;
    }

    private static BigDecimal sum(List<Expense> list) {
        return list.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
