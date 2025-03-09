package com.cs453.expensetrackingapp;

import android.util.Log;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

public class ExpenseCalculator {


    // Helper method: Flatten the map of expenses (grouped by Category) into a single List.
    public static List<Expense> flattenExpenses(Map<Category, List<Expense>> expenseMap) {
        List<Expense> allExpenses = new ArrayList<>();
        for (List<Expense> expenses : expenseMap.values()) {
            allExpenses.addAll(expenses);
        }
        return allExpenses;
    }

    // Get total cost for a specific date.
    public static BigDecimal getTotalCostByDate(Map<Category, List<Expense>> expenseMap,int year, int month, int date) {
        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : flattenExpenses(expenseMap)) {
            LocalDate d = expense.getExpenseDate();
            if (d.getYear() == year && d.getMonthValue() == month && d.getDayOfMonth() == date) {
                total = total.add(expense.getCost());
            }
        }
        return total;
    }

    // Get list of expenses for a specific date.
    public static List<Expense> getExpensesByDate(Map<Category, List<Expense>> expenseMap,  int year, int month, int date) {
        List<Expense> result = new ArrayList<>();
        for (Expense expense : flattenExpenses(expenseMap)) {
            LocalDate d = expense.getExpenseDate();
            if (d.getYear() == year && d.getMonthValue() == month && d.getDayOfMonth() == date) {
                result.add(expense);
            }
        }
        return result;
    }

    // Get total cost for a specific month (given year and month).
    public static BigDecimal getTotalCostByMonth(Map<Category, List<Expense>> expenseMap, int year, int month) {
        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : flattenExpenses(expenseMap)) {
            LocalDate d = expense.getExpenseDate();
            if (d.getYear() == year && d.getMonthValue() == month) {
                total = total.add(expense.getCost());
            }
        }
        return total;
    }

    // Get list of expenses for a specific month.
    public static List<Expense> getExpensesByMonth(Map<Category, List<Expense>> expenseMap, int year, int month) {
        List<Expense> result = new ArrayList<>();
        for (Expense expense : flattenExpenses(expenseMap)) {
            LocalDate d = expense.getExpenseDate();
            if (d.getYear() == year && d.getMonthValue() == month) {
                result.add(expense);
            }
        }
        return result;
    }

    // Get total cost for a specific year.
    public static BigDecimal getTotalCostByYear(Map<Category, List<Expense>> expenseMap, int year) {
        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : flattenExpenses(expenseMap)) {
            if (expense.getExpenseDate().getYear() == year) {
                total = total.add(expense.getCost());
            }
        }
        return total;
    }

    // Get list of expenses for a specific year.
    public static List<Expense> getExpensesByYear(Map<Category, List<Expense>> expenseMap, int year) {
        List<Expense> result = new ArrayList<>();
        for (Expense expense : flattenExpenses(expenseMap)) {
            if (expense.getExpenseDate().getYear() == year) {
                result.add(expense);
            }
        }
        return result;
    }

    /**
     * For a given year, returns a list of 12 lists.
     * Each inner list contains expenses for a month (index 0: January, index 11: December).
     */
    public static List<List<Expense>> getMonthlyExpensesByYear(Map<Category, List<Expense>> expenseMap, int year) {
        // Initialize a list with 12 empty lists.
        List<List<Expense>> monthlyExpenses = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            monthlyExpenses.add(new ArrayList<>());
        }

        for (Expense expense : flattenExpenses(expenseMap)) {
            LocalDate d = expense.getExpenseDate();
            if (d.getYear() == year) {
                int monthIndex = d.getMonthValue() - 1; // Convert 1-12 to 0-11 index.
                monthlyExpenses.get(monthIndex).add(expense);
            }
        }
        return monthlyExpenses;
    }

    public static Map<Category, List<Expense>> groupExpensesByYear(List<Expense> expenses, int year) {
        Map<Category, List<Expense>> result = new HashMap<>();
        for (Expense expense : expenses) {
            if (expense.getExpenseDate().getYear() == year) {
                result.computeIfAbsent(expense.getCategory(), k -> new ArrayList<>()).add(expense);
            }
        }
        return result;
    }

    public static Map<Category, List<Expense>> groupExpensesByMonth(List<Expense> expenses, int year, int month) {
        Map<Category, List<Expense>> result = new HashMap<>();
        for (Expense expense : expenses) {
            LocalDate date = expense.getExpenseDate();
            if (date.getYear() == year && date.getMonthValue() == month) {
                result.computeIfAbsent(expense.getCategory(), k -> new ArrayList<>()).add(expense);
            }
        }
        return result;
    }

    public static Map<Category, List<Expense>> groupExpensesByDay(List<Expense> expenses, int year, int month, int day) {
        Map<Category, List<Expense>> result = new HashMap<>();
        for (Expense expense : expenses) {
            LocalDate date = expense.getExpenseDate();
            if (date.getYear() == year && date.getMonthValue() == month && date.getDayOfMonth() == day) {
                result.computeIfAbsent(expense.getCategory(), k -> new ArrayList<>()).add(expense);
            }
        }
        return result;
    }

    public static List<Expense> generateFakeCurrentMonthExpenses(int count) {
        List<Expense> expenses = new ArrayList<>();
        Random random = new Random();
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        int month = today.getMonthValue();

        // Define default category names
        String[] defaultCategories = {"FOOD", "TRANSPORTATION", "ENTERTAINMENT", "UTILITIES", "HEALTH", "OTHER"};

        for (int i = 0; i < count; i++) {
            // Random day between 1 and 28 (for simplicity)
            int day = random.nextInt(28) + 1;
            LocalDate date = LocalDate.of(year, month, day);

            String expenseName = "Expense " + (i + 1);
            // Pick a random category
            String categoryName = defaultCategories[random.nextInt(defaultCategories.length)];
            Category category = Category.valueOf(categoryName);

            // Random cost between 10 and 100
            BigDecimal cost = BigDecimal.valueOf(10 + random.nextDouble() * 90);
            String reason = "Reason for " + expenseName;
            String notes = "Notes for " + expenseName;

            Expense expense = new Expense(date, expenseName, category, cost, reason, notes);
            expenses.add(expense);
        }
        return expenses;
    }

    // (Optional) For debugging: Print the map contents.
    public static void printExpenseMap(Map<Category, List<Expense>> expenseMap) {
        for (Map.Entry<Category, List<Expense>> entry : expenseMap.entrySet()) {
            Log.d("map info","Category: " + entry.getKey());
            for (Expense expense : entry.getValue()) {
                Log.d("map info","  " + expense.getExpenseName() + " | "
                        + expense.getExpenseDate() + " | "
                        + expense.getCost());
            }
        }
    }

    public static String getOrdinal(int number) {
        if (number <= 0) {
            throw new IllegalArgumentException("Number must be positive");
        }
        // Special cases for 11, 12, and 13: they always use "th"
        if (number % 100 >= 11 && number % 100 <= 13) {
            return number + "th";
        }
        // Otherwise, use based on the last digit.
        switch (number % 10) {
            case 1: return number + "st";
            case 2: return number + "nd";
            case 3: return number + "rd";
            default: return number + "th";
        }
    }

}
