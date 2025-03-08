package com.cs453.expensetrackingapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.math.BigDecimal;
import java.text.DateFormatSymbols;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class MainActivity extends AppCompatActivity implements ExpenseDataProvider {
//    private Map<Category, List<Expense>> map;
//    private ViewPager2 viewPager;
//    private int currentYear = LocalDate.now().getYear();
//    private Button btnMonthPicker;
//    private TabLayout tabLayout;
//    private Toolbar toolbar;
//    private TabLayoutMediator tabMediator;
//
//    // Mode flag: true for Month mode, false for Day mode.
//    private boolean isMonthMode = true;
//
//    // Selected month (1-12). In Month mode, this is the currently visible month.
//    private int selectedMonth = LocalDate.now().getMonthValue();
//
//    private ExpensePageAdapter expensePageAdapter;
//    private ExpenseDayPageAdapter expenseDayPageAdapter;
//
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_main);
//        initializeMap();
//
//        // Set up Toolbar as ActionBar.
//        toolbar = findViewById(R.id.toolbar);
//        setSupportActionBar(toolbar);
//        // Show navigation (back) icon only when in Day mode.
//        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);
//
//        btnMonthPicker = findViewById(R.id.btn_month_picker);
//        tabLayout = findViewById(R.id.tab_layout);
//        viewPager = findViewById(R.id.view_pager_expenses);
//
//        currentYear = LocalDate.now().getYear();
//        selectedMonth = LocalDate.now().getMonthValue(); // 1 to 12
//        // For current year, show only pages up to current month.
//        int pageCount = (currentYear == LocalDate.now().getYear()) ? selectedMonth : 12;
//        setMonthMode(pageCount, currentYear);
//
//        // Set initial button text: "year - MonthName"
//        updateMonthPickerButton(currentYear, selectedMonth);
//        // Date picker for month and year.
//        btnMonthPicker.setOnClickListener(v -> {
//            Calendar c = Calendar.getInstance();
//            int defaultYear = c.get(Calendar.YEAR);
//            int defaultMonth = c.get(Calendar.MONTH); // 0-based
//            int defaultDay = c.get(Calendar.DAY_OF_MONTH);
//            DatePickerDialog datePickerDialog = new DatePickerDialog(MainActivity.this,
//                    (view, selectedYear, selectedMonth0, selectedDay) -> {
//                        currentYear = selectedYear;
//                        // If the selected year is less than current, we show 12 pages; if it's current year, up to current month.
//                        int newPageCount = (selectedYear < LocalDate.now().getYear())
//                                ? 12 : LocalDate.now().getMonthValue();
//                        // Update selected month (convert 0-based to 1-based)
//                        selectedMonth = selectedMonth0 + 1;
//                        updateMonthPickerButton(currentYear, selectedMonth);
//                        // In Month mode, switch adapter accordingly.
//                        isMonthMode = true;
//                        getSupportActionBar().setDisplayHomeAsUpEnabled(false);
//                        setMonthMode(newPageCount, currentYear);
//                        viewPager.setCurrentItem(selectedMonth0, false);
//                    }, defaultYear, defaultMonth, defaultDay);
//            datePickerDialog.show();
//        });
//
//        // When in Month mode, tapping a month tab switches to Day mode.
//        // We add a listener to TabLayout that when a tab is reselected, we switch mode.
//        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
//            @Override
//            public void onTabSelected(TabLayout.Tab tab) {
//                // Only switch to Day mode if we're in Month mode and the selected year is the current year.
//                if (isMonthMode && currentYear == LocalDate.now().getYear()) {
//                    int monthIndex = tab.getPosition(); // 0-based: January = 0
//                    selectedMonth = monthIndex + 1;
//                    switchToDayMode(currentYear, selectedMonth);
//                }
//            }
//            @Override public void onTabUnselected(TabLayout.Tab tab) { }
//            @Override
//            public void onTabReselected(TabLayout.Tab tab) {
//                if (isMonthMode && currentYear == LocalDate.now().getYear()) {
//                    int monthIndex = tab.getPosition();
//                    selectedMonth = monthIndex + 1;
//                    switchToDayMode(currentYear, selectedMonth);
//                }
//            }
//        });
//
//        // When swiping pages in Month mode, update the button text.
//        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
//            @Override
//            public void onPageSelected(int position) {
//                if (isMonthMode) {
//                    selectedMonth = position + 1;
//                    updateMonthPickerButton(currentYear, selectedMonth);
//                } else {
//                    // For Day mode, you could update button text if desired.
//                }
//            }
//        });
//
////        String[] monthsArray = new DateFormatSymbols().getMonths();
////
////        expensePageAdapter = new ExpensePageAdapter(this, pageCount, currentYear, this);
////        viewPager.setAdapter(expensePageAdapter);
////        viewPager.setCurrentItem(selectedMonth - 1, false);
////
////        // Attach TabLayoutMediator.
////        tabMediator = new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
////            // Use full month name.
////            tab.setText(monthsArray[position]);
////        });
////        tabMediator.attach();
//
////        // Update btnMonthPicker click listener to show DatePickerDialog.
////        btnMonthPicker.setOnClickListener(v -> {
////            Calendar c = Calendar.getInstance();
////            int defaultYear = c.get(Calendar.YEAR);
////            int defaultMonth = c.get(Calendar.MONTH);
////            int defaultDay = c.get(Calendar.DAY_OF_MONTH);
////            DatePickerDialog datePickerDialog = new DatePickerDialog(MainActivity.this,
////                    (view, selectedYear, selectedMonth, selectedDay) -> {
////                        // Update the button text.
////                        btnMonthPicker.setText(selectedYear + " - " + monthsArray[selectedMonth]);
////                        // Update currentYear.
////                        currentYear = selectedYear;
////                        // Determine page count: if selected year is earlier than current, show 12 months; if current, only up to current month.
////                        int newPageCount = (selectedYear < LocalDate.now().getYear())
////                                ? 12 : LocalDate.now().getMonthValue();
////                        // Recreate adapter with new page count and year.
////                        expensePageAdapter = new ExpensePageAdapter(MainActivity.this, newPageCount, currentYear, MainActivity.this);
////                        viewPager.setAdapter(expensePageAdapter);
////                        // Update current item to the selected month (0-indexed).
////                        viewPager.setCurrentItem(selectedMonth, false);
////                        // Detach and reattach TabLayoutMediator to reflect changes.
////                        tabMediator.detach();
////                        tabMediator = new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
////                            tab.setText(monthsArray[position]);
////                        });
////                        tabMediator.attach();
////                    }, defaultYear, defaultMonth, defaultDay);
////            datePickerDialog.show();
////        });
////
////        // Update button text when swiping pages.
////        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
////            @Override
////            public void onPageSelected(int position) {
////                // Update the button text to reflect the currently visible tab.
////                btnMonthPicker.setText(currentYear + " - " + monthsArray[position]);
////            }
////        });
//    }
//
//    // Switch to Day mode for the given year and selected month.
//    private void switchToDayMode(int year, int month) {
//        isMonthMode = false;
//        // Enable the back navigation icon to go back to month mode.
//        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//        int daysInMonth = YearMonth.of(year, month).lengthOfMonth();
//        expenseDayPageAdapter = new ExpenseDayPageAdapter(this, daysInMonth, year, month, this);
//        viewPager.setAdapter(expenseDayPageAdapter);
//        // Set up TabLayoutMediator for days.
//        if (tabMediator != null) tabMediator.detach();
//        tabMediator = new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
//            // Display day numbers.
//            tab.setText(String.valueOf(position + 1));
//        });
//        tabMediator.attach();
//    }
//
//
//
//    // Update the button text to "year - MonthName"
//    private void updateMonthPickerButton(int year, int month) {
//        String monthName = new DateFormatSymbols().getMonths()[month - 1];
//        btnMonthPicker.setText(year + " - " + monthName);
//    }
//
//    // Set up Month mode: adapter shows months (January to pageCount).
//    private void setMonthMode(int pageCount, int year) {
//        isMonthMode = true;
//        expensePageAdapter = new ExpensePageAdapter(this, pageCount, year, this);
//        viewPager.setAdapter(expensePageAdapter);
//        // Set up TabLayoutMediator for month names.
//        if (tabMediator != null) tabMediator.detach();
//        tabMediator = new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
//            String[] months = new DateFormatSymbols().getMonths();
//            tab.setText(months[position]);
//        });
//        tabMediator.attach();
//    }

    private Map<Category, List<Expense>> map;
    private ViewPager2 viewPager;
    private ExpensePageAdapter expensePageAdapter;
    private int currentYear = LocalDate.now().getYear();
    private Button btnMonthPicker;
    private TabLayoutMediator tabMediator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        initializeMap();

        viewPager = findViewById(R.id.view_pager_expenses);
        btnMonthPicker = findViewById(R.id.btn_month_picker);

        // Determine initial settings based on current date.
        int currentMonth = LocalDate.now().getMonthValue(); // 1 to 12
        currentYear = LocalDate.now().getYear();
        String[] monthsArray = new DateFormatSymbols().getMonths();
        String currentMonthName = monthsArray[currentMonth - 1];
        btnMonthPicker.setText(currentYear + " - " + currentMonthName);

        // If current year is selected, use currentMonth pages; otherwise, 12 pages.
        int pageCount = currentMonth;
        expensePageAdapter = new ExpensePageAdapter(this, pageCount, currentYear, this);
        viewPager.setAdapter(expensePageAdapter);
        viewPager.setCurrentItem(currentMonth - 1, false);

        // Attach TabLayoutMediator.
        TabLayout tabLayout = findViewById(R.id.tab_layout);
        tabMediator = new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            // Use full month name.
            tab.setText(monthsArray[position]);
        });
        tabMediator.attach();

        // Update btnMonthPicker click listener to show DatePickerDialog.
        btnMonthPicker.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            int defaultYear = c.get(Calendar.YEAR);
            int defaultMonth = c.get(Calendar.MONTH); // 0-based
            int defaultDay = c.get(Calendar.DAY_OF_MONTH);
            DatePickerDialog datePickerDialog = new DatePickerDialog(MainActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        // Update the button text.
                        btnMonthPicker.setText(selectedYear + " - " + monthsArray[selectedMonth]);
                        // Update currentYear.
                        currentYear = selectedYear;
                        // Determine page count: if selected year is earlier than current, show 12 months; if current, only up to current month.
                        int newPageCount = (selectedYear < LocalDate.now().getYear())
                                ? 12 : LocalDate.now().getMonthValue();
                        // Recreate adapter with new page count and year.
                        expensePageAdapter = new ExpensePageAdapter(MainActivity.this, newPageCount, currentYear, MainActivity.this);
                        viewPager.setAdapter(expensePageAdapter);
                        // Update current item to the selected month (0-indexed).
                        viewPager.setCurrentItem(selectedMonth, false);
                        // Detach and reattach TabLayoutMediator to reflect changes.
                        tabMediator.detach();
                        tabMediator = new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
                            tab.setText(monthsArray[position]);
                        });
                        tabMediator.attach();
                    }, defaultYear, defaultMonth, defaultDay);
            datePickerDialog.show();
        });

        // Update button text when swiping pages.
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                // Update the button text to reflect the currently visible tab.
                btnMonthPicker.setText(currentYear + " - " + monthsArray[position]);
            }
        });
    }

    public void initializeMap() {
        map = new HashMap<>();
        // Get the preloaded categories from our Category class.
        List<Category> categories = new ArrayList<>(Category.getAllCategories().values());
        Random random = new Random();

        // Generate 600 fake expenses.
        for (int i = 0; i < 600; i++) {
            // Pick a random category.
            Category category = categories.get(random.nextInt(categories.size()));

            // Randomly choose a year: 2024 or 2025.
            int year = random.nextBoolean() ? 2024 : 2025;
            // Random month between 1 and 12.
            int month = random.nextInt(12) + 1;
            // Random day between 1 and 28 (for simplicity across all months).
            int day = random.nextInt(28) + 1;
            LocalDate expenseDate = LocalDate.of(year, month, day);

            // Create expense details.
            String expenseName = "Expense " + (i + 1);
            // Generate a cost between 10 and 100.
            BigDecimal cost = BigDecimal.valueOf(10 + random.nextDouble() * 90);
            String reason = "Reason " + (i + 1);
            String notes = "Notes for expense " + (i + 1);

            Expense expense = new Expense(expenseDate, expenseName, category, cost, reason, notes);

            // Add the expense to the list corresponding to its category.
            map.computeIfAbsent(category, k -> new ArrayList<>()).add(expense);
        }
    }

//    // Handle toolbar back navigation.
//    @Override
//    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
//        // Check if back (home) was pressed.
//        if (item.getItemId() == android.R.id.home) {
//            if (!isMonthMode) {
//                // If in Day mode, switch back to Month mode.
//                int currentMonthPages = (currentYear == LocalDate.now().getYear())
//                        ? LocalDate.now().getMonthValue() : 12;
//                setMonthMode(currentMonthPages, currentYear);
//                // Set current item to selectedMonth - 1.
//                viewPager.setCurrentItem(selectedMonth - 1, false);
//                // Hide the back icon.
//                getSupportActionBar().setDisplayHomeAsUpEnabled(false);
//                return true;
//            }
//        }
//        return super.onOptionsItemSelected(item);
//    }
//

    @Override
    public List<Expense> getExpensesForMonth(int year, int month) {
        return ExpenseCalculator.getExpensesByMonth(map, year, month);
    }

    @Override
    public List<Expense> getExpensesForDay(int year, int month, int day) {
        return ExpenseCalculator.getExpensesByDate(map, year, month, day);
    }
}