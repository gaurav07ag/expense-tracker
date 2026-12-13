package com.expensetracker.service;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.storage.CsvExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ExpenseServiceTest {

    @TempDir
    Path tempDir;

    private Path dataFile;
    private ExpenseService service;

    @BeforeEach
    void setUp() throws IOException {
        dataFile = tempDir.resolve("expenses.csv");
        service = new ExpenseService(new CsvExpenseRepository(dataFile));
    }

    @Test
    void addAssignsIncrementingIds() throws IOException {
        Expense a = service.add("Lunch", new BigDecimal("150"), Category.FOOD, LocalDate.of(2026, 1, 5));
        Expense b = service.add("Bus", new BigDecimal("30"), Category.TRANSPORT, LocalDate.of(2026, 1, 6));
        assertEquals(1, a.getId());
        assertEquals(2, b.getId());
    }

    @Test
    void rejectsInvalidAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> service.add("Bad", new BigDecimal("-5"), Category.OTHER, LocalDate.now()));
        assertThrows(IllegalArgumentException.class,
                () -> service.add("Zero", BigDecimal.ZERO, Category.OTHER, LocalDate.now()));
    }

    @Test
    void rejectsBlankDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> service.add("   ", new BigDecimal("10"), Category.OTHER, LocalDate.now()));
    }

    @Test
    void deleteRemovesExpense() throws IOException {
        Expense e = service.add("Movie", new BigDecimal("250"), Category.ENTERTAINMENT, LocalDate.now());
        assertTrue(service.delete(e.getId()));
        assertFalse(service.delete(e.getId()));
        assertTrue(service.findById(e.getId()).isEmpty());
    }

    @Test
    void totalsAreCalculatedCorrectly() throws IOException {
        service.add("Groceries", new BigDecimal("500.50"), Category.FOOD, LocalDate.of(2026, 2, 1));
        service.add("Snacks", new BigDecimal("49.50"), Category.FOOD, LocalDate.of(2026, 2, 3));
        service.add("Electricity", new BigDecimal("1200"), Category.BILLS, LocalDate.of(2026, 3, 1));

        assertEquals(new BigDecimal("1750.00"), service.total());
        assertEquals(new BigDecimal("550.00"), service.totalForMonth(YearMonth.of(2026, 2)));

        Map<Category, BigDecimal> byCategory = service.totalsByCategory();
        assertEquals(new BigDecimal("550.00"), byCategory.get(Category.FOOD));
        assertEquals(new BigDecimal("1200.00"), byCategory.get(Category.BILLS));
        assertFalse(byCategory.containsKey(Category.HEALTH));
    }

    @Test
    void listAllIsSortedNewestFirst() throws IOException {
        service.add("Old", new BigDecimal("10"), Category.OTHER, LocalDate.of(2025, 12, 1));
        service.add("New", new BigDecimal("10"), Category.OTHER, LocalDate.of(2026, 1, 1));
        List<Expense> all = service.listAll();
        assertEquals("New", all.get(0).getDescription());
        assertEquals("Old", all.get(1).getDescription());
    }

    @Test
    void dataPersistsAcrossInstances() throws IOException {
        service.add("Book, with comma", new BigDecimal("399"), Category.EDUCATION, LocalDate.of(2026, 4, 10));
        service.add("Medicine", new BigDecimal("120"), Category.HEALTH, LocalDate.of(2026, 4, 11));

        ExpenseService reloaded = new ExpenseService(new CsvExpenseRepository(dataFile));
        assertEquals(2, reloaded.listAll().size());
        assertEquals("Book, with comma", reloaded.findById(1).orElseThrow().getDescription());

        // New IDs continue after the highest stored ID
        Expense next = reloaded.add("Taxi", new BigDecimal("80"), Category.TRANSPORT, LocalDate.now());
        assertEquals(3, next.getId());
    }

    @Test
    void categoryParsingIsCaseInsensitive() {
        assertEquals(Category.FOOD, Category.fromString("food"));
        assertEquals(Category.BILLS, Category.fromString(" Bills "));
        assertThrows(IllegalArgumentException.class, () -> Category.fromString("travelling"));
    }
}
