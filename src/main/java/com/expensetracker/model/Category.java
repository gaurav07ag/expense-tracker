package com.expensetracker.model;

/**
 * Spending categories supported by the tracker.
 */
public enum Category {
    FOOD,
    TRANSPORT,
    SHOPPING,
    BILLS,
    ENTERTAINMENT,
    HEALTH,
    EDUCATION,
    OTHER;

    /**
     * Parses a category name case-insensitively.
     *
     * @throws IllegalArgumentException if the name does not match any category
     */
    public static Category fromString(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Category cannot be empty");
        }
        try {
            return Category.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown category: " + name);
        }
    }
}
