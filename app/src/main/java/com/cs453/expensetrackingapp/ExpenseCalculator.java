package com.cs453.expensetrackingapp;

import android.util.Log;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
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

    public static BigDecimal getDayCategoryAverageCost(Map<Category, List<Expense>> expenseMap, int year, int month, int day) {
        List<Expense> allExpenses = flattenExpenses(expenseMap);
        BigDecimal total = BigDecimal.ZERO;
        Set<Category> distinctCategories = new HashSet<>();
        for (Expense expense : allExpenses) {
            LocalDate date = expense.getExpenseDate();
            if (date.getYear() == year && date.getMonthValue() == month && date.getDayOfMonth() == day) {
                total = total.add(expense.getCost());
                distinctCategories.add(expense.getCategory());
            }
        }
        if (distinctCategories.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return total.divide(BigDecimal.valueOf(distinctCategories.size()), 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal getMonthCategoryAverageCost(Map<Category, List<Expense>> expenseMap, int year, int month) {
        List<Expense> allExpenses = flattenExpenses(expenseMap);
        BigDecimal total = BigDecimal.ZERO;
        Set<Category> distinctCategories = new HashSet<>();
        for (Expense expense : allExpenses) {
            LocalDate date = expense.getExpenseDate();
            if (date.getYear() == year && date.getMonthValue() == month) {
                total = total.add(expense.getCost());
                distinctCategories.add(expense.getCategory());
            }
        }
        if (distinctCategories.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return total.divide(BigDecimal.valueOf(distinctCategories.size()), 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal getYearCategoryAverageCost(Map<Category, List<Expense>> expenseMap, int year) {
        List<Expense> allExpenses = flattenExpenses(expenseMap);
        BigDecimal total = BigDecimal.ZERO;
        Set<Category> distinctCategories = new HashSet<>();
        for (Expense expense : allExpenses) {
            LocalDate date = expense.getExpenseDate();
            if (date.getYear() == year) {
                total = total.add(expense.getCost());
                distinctCategories.add(expense.getCategory());
            }
        }
        if (distinctCategories.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return total.divide(BigDecimal.valueOf(distinctCategories.size()), 2, RoundingMode.HALF_UP);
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

    // For debugging: Print the map contents.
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
