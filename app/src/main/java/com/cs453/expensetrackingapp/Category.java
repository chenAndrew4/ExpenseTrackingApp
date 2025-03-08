package com.cs453.expensetrackingapp;

import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Category {
    private static final Map<String, Category> categories = new HashMap<>();

    private final String name;

    // Private constructor ensures controlled creation of categories.
    private Category(String name) {
        this.name = name;
    }

    /**
     * Returns an unmodifiable view of all categories.
     */
    public static Map<String, Category> getAllCategories() {
        return Collections.unmodifiableMap(categories);
    }

    /**
     * Creates or retrieves a category by name.
     */
    public static Category valueOf(String name) {
        // Normalize name if needed, e.g., uppercase
        String key = name.trim().toUpperCase();
        // Create a new category if it doesn't already exist.
        synchronized (categories) {
            if (!categories.containsKey(key)) {
                categories.put(key, new Category(key));
            }
            return categories.get(key);
        }
    }

    @NonNull
    @Override
    public String toString() {
        return name;
    }

    // Pre-load default categories.
    static {
        valueOf("FOOD");
        valueOf("TRANSPORTATION");
        valueOf("ENTERTAINMENT");
        valueOf("UTILITIES");
        valueOf("HEALTH");
        valueOf("OTHER");
    }


}
