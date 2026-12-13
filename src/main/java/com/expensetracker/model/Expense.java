package com.expensetracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A single expense entry. Immutable.
 */
public final class Expense {

    private final int id;
    private final String description;
    private final BigDecimal amount;
    private final Category category;
    private final LocalDate date;

    public Expense(int id, String description, BigDecimal amount, Category category, LocalDate date) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be empty");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        this.id = id;
        this.description = description.trim();
        this.amount = amount.setScale(2, java.math.RoundingMode.HALF_UP);
        this.category = Objects.requireNonNull(category, "Category cannot be null");
        this.date = Objects.requireNonNull(date, "Date cannot be null");
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Category getCategory() {
        return category;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Expense other)) return false;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return String.format("%-4d %-12s %-14s %10s  %s",
                id, date, category, amount.toPlainString(), description);
    }
}
