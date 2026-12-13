package com.expensetracker.storage;

import com.expensetracker.model.Expense;

import java.io.IOException;
import java.util.List;

/**
 * Abstraction over where expenses are persisted.
 */
public interface ExpenseRepository {

    List<Expense> loadAll() throws IOException;

    void saveAll(List<Expense> expenses) throws IOException;
}
