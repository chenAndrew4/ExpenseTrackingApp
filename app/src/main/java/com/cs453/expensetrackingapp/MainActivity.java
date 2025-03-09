package com.cs453.expensetrackingapp;

import android.app.DatePickerDialog;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormatSymbols;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;


public class MainActivity extends AppCompatActivity implements ExpenseDataProvider {
    private Map<Category, List<Expense>> map;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private Button btnMonthPicker;
    private TextView tvPickMode, tvTotalBottom, tvAverageBottom; // This is the TextView that toggles between "Month" and "Day Mode"
    private Toolbar toolbar;
    private TabLayoutMediator tabMediator;
    // Mode flag: true for Month, false for Day mode.
    private boolean isMonthMode = true;
    // Selected year and month for which we display data.
    private int currentYear = LocalDate.now().getYear();
    private int selectedMonth = LocalDate.now().getMonthValue();
    private int currentMonth = LocalDate.now().getMonthValue();
    // For Day mode, we need the current day (if applicable)
    private int currentDay = LocalDate.now().getDayOfMonth();
    private int selectedDay = LocalDate.now().getDayOfMonth();
    private ExpensePageAdapter expensePageAdapter;
    private ExpenseDayPageAdapter expenseDayPageAdapter;
    private boolean groupByCategory;
    private Drawable monthIcon;
    private Drawable dayIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        initializeMap();

        // Set up Toolbar as ActionBar.
        toolbar = findViewById(R.id.toolbar);
        toolbar.setOverflowIcon(ContextCompat.getDrawable(this, R.drawable.ic_overflow_white));
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);

        // Find views from layout.
        btnMonthPicker = findViewById(R.id.btn_month_picker);
        // tvPickMode is the TextView that shows "Month" or "Day Mode"
        tvPickMode = findViewById(R.id.tv_pick_a_month);
        tabLayout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.view_pager_expenses);
        monthIcon = ContextCompat.getDrawable(this, R.drawable.calendar_view_month_24px);
        dayIcon = ContextCompat.getDrawable(this, R.drawable.calendar_view_day_24px);
        // Find the total TextViews.
        tvTotalBottom = findViewById(R.id.tv_total_bottom);
        tvAverageBottom = findViewById(R.id.tv_average_bottom);


        // Set initial values based on current date.
        currentYear = LocalDate.now().getYear();
        selectedMonth = LocalDate.now().getMonthValue();
        currentDay = LocalDate.now().getDayOfMonth();
        String currentMonthName = new DateFormatSymbols().getMonths()[selectedMonth - 1];
        btnMonthPicker.setText(currentYear + " - " + currentMonthName);
        tvPickMode.setText("Month");
        tvPickMode.setCompoundDrawablesRelativeWithIntrinsicBounds(null, monthIcon, null, null);


        // Start in Month.
        groupByCategory = false;
        int pageCount = (currentYear == LocalDate.now().getYear()) ? selectedMonth : 12;
        setMonthMode(pageCount, currentYear, selectedMonth);
        viewPager.setCurrentItem(selectedMonth, false);
        updateTotalsForMonthMode(currentYear, selectedMonth);

        // Toggle tvPickMode on click.
        tvPickMode.setOnClickListener(v -> {
            // Toggle mode.
            if (tvPickMode.getText().toString().trim().equalsIgnoreCase("Month")) {
                // Switch to Day mode.
                tvPickMode.setText("Day");
                tvPickMode.setCompoundDrawablesRelativeWithIntrinsicBounds(null, dayIcon, null, null);
                // In Day mode, use ExpenseDayPageAdapter for the selected month.
                switchToDayMode(currentYear, selectedMonth, selectedDay);
            } else {
                // Switch back to Month.
                tvPickMode.setText("Month");
                tvPickMode.setCompoundDrawablesRelativeWithIntrinsicBounds(null, monthIcon, null, null);
                int newPageCount = (currentYear == LocalDate.now().getYear()) ? currentMonth : 12;
                setMonthMode(newPageCount, currentYear, selectedMonth);
                viewPager.setCurrentItem(selectedMonth - 1, false);
                // Hide the back icon.
                Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);
            }
        });

        // Date picker for month and year (the button still uses DatePickerDialog).
        btnMonthPicker.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            int defaultYear = c.get(Calendar.YEAR);
            int defaultMonth = c.get(Calendar.MONTH);
            int defaultDay = c.get(Calendar.DAY_OF_MONTH);
            DatePickerDialog datePickerDialog = new DatePickerDialog(MainActivity.this,
                    (view, selectedYear, selectedMonth0, selectedDay) -> {
                        // Update currentYear and selectedMonth.
                        currentYear = selectedYear;
                        selectedMonth = selectedMonth0 + 1;
                        this.selectedDay = selectedDay;

                        // Update the button text.
                        String[] months = new DateFormatSymbols().getMonths();
                        btnMonthPicker.setText(currentYear + " - " + months[selectedMonth0]);

                        // Recreate adapter based on Month.
                        if (tvPickMode.getText().toString().trim().equalsIgnoreCase("Month")) {
                            // Month.
                            int newPageCount = (selectedYear < LocalDate.now().getYear())
                                    ? 12 : LocalDate.now().getMonthValue();
                            setMonthMode(newPageCount, currentYear, selectedMonth);
                            viewPager.setCurrentItem(selectedMonth0, false);
                        } else {
                            // Day mode.
                            switchToDayMode(currentYear, selectedMonth, selectedDay);
//                            // If selected month is current year and current month, update current day.
//                            if (currentYear == LocalDate.now().getYear() && selectedMonth == LocalDate.now().getMonthValue()) {
//                                selectedDay = LocalDate.now().getDayOfMonth();
//                            } else {
//                                currentDay = 1;
//                            }
                            viewPager.setCurrentItem(selectedDay - 1, false);
                        }
                    }, defaultYear, defaultMonth, defaultDay);
            datePickerDialog.show();
        });

        // When swiping pages, update the button text and (if in Day mode) the tvPickMode text.
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                String[] months = new DateFormatSymbols().getMonths();
                if (tvPickMode.getText().toString().trim().equalsIgnoreCase("Month")) {
                    // Month.
                    selectedMonth = position + 1;
                    btnMonthPicker.setText(currentYear + " - " + months[position]);
                    viewPager.setCurrentItem(position);
                    updateTotalsForMonthMode(currentYear, selectedMonth);
                } else {
                    // Day mode.
                    // Update button text to include the day, if desired, or leave as is.
                    btnMonthPicker.setText(ExpenseCalculator.getOrdinal(position + 1) + " - " + months[selectedMonth - 1] + " - " + currentYear);
                    updateTotalsForDayMode(currentYear, selectedMonth, position + 1);
                }
            }
        });
    }

    private void updateTotalsForDayMode(int selectedYear, int selectedMonth, int selectedDay) {
        // top row shows monthly total for the selected month.
        String monthName = new DateFormatSymbols().getShortMonths()[selectedMonth - 1];
        toolbar.setTitle(monthName + " :\n$" + ExpenseCalculator.getTotalCostByMonth(map, selectedYear, selectedMonth).setScale(2, RoundingMode.HALF_UP).toString());
        tvTotalBottom.setText( ExpenseCalculator.getOrdinal(selectedDay)  + " Total: $" + ExpenseCalculator.getTotalCostByDate(map, selectedYear, selectedMonth, selectedDay).setScale(2, RoundingMode.HALF_UP).toString());
        tvAverageBottom.setText("Category Average: $" + ExpenseCalculator.getDayCategoryAverageCost(map, selectedYear, selectedMonth, selectedDay).setScale(2, RoundingMode.HALF_UP).toString());
    }

    private void updateTotalsForMonthMode(int selectedYear, int selectedMonth) {
        // Top row shows yearly total.
        toolbar.setTitle(selectedYear + " :\n$" + ExpenseCalculator.getTotalCostByYear(map, selectedYear).setScale(2, RoundingMode.HALF_UP).toString());
        // Bottom row shows monthly total for the selected month.
        String monthName = new DateFormatSymbols().getShortMonths()[selectedMonth - 1];
        String totalForMonth = ExpenseCalculator.getTotalCostByMonth(map, selectedYear, selectedMonth).setScale(2, RoundingMode.HALF_UP).toString();
        tvTotalBottom.setText(monthName + " Total : $" + totalForMonth);
        tvAverageBottom.setText("Category Average: $" + ExpenseCalculator.getMonthCategoryAverageCost(map, selectedYear, selectedMonth).setScale(2, RoundingMode.HALF_UP).toString());
    }

    // Switch to Month: use ExpensePageAdapter.
    private void setMonthMode(int pageCount, int year, int selectedMonth) {
        isMonthMode = true;
        expensePageAdapter = new ExpensePageAdapter(this, pageCount, year, this, groupByCategory);
        viewPager.setAdapter(expensePageAdapter);
        // Set up TabLayoutMediator for month names.
        if (tabMediator != null) tabMediator.detach();
        String[] months = new DateFormatSymbols().getMonths();
        tabMediator = new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(months[position]);
        });
        tabMediator.attach();
        updateTotalsForMonthMode(year, selectedMonth);
    }

    // Switch to Day mode for the given year and selected month.
    private void switchToDayMode(int year, int month, int day) {
        isMonthMode = false;
        // Enable the toolbar back icon so user can return to Month.
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);

        // set up pager
        int daysInMonth = YearMonth.of(year, month).lengthOfMonth();
        int pageCount = (LocalDate.now().getYear() == year && LocalDate.now().getMonthValue() == month && LocalDate.now().getDayOfMonth() == day ? day : daysInMonth);
        expenseDayPageAdapter = new ExpenseDayPageAdapter(this, pageCount, year, month, this, groupByCategory);
        viewPager.setAdapter(expenseDayPageAdapter);

        // Set up TabLayoutMediator for day numbers.
        if (tabMediator != null) tabMediator.detach();
        tabMediator = new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(String.valueOf(position + 1));
        });
        tabMediator.attach();

        // index
        currentDay = LocalDate.now().getDayOfMonth();
        viewPager.setCurrentItem(currentDay - 1, false);
        updateTotalsForDayMode(year, month, day);
//        updateMonthPickerButton(year, selectedMonth);
    }

    private void updateMonthPickerButton(int year, int month, int day) {
        String monthName = new DateFormatSymbols().getMonths()[month - 1];
        if (tvPickMode.getText().toString().trim().equalsIgnoreCase("Month")) {
            btnMonthPicker.setText(year + " - " + monthName);
        } else {
            btnMonthPicker.setText(ExpenseCalculator.getOrdinal(day) + " - " + monthName + " - " + year);
        }
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        // In default view mode, show add expense and category view options.
        if (!groupByCategory) {
            menu.findItem(R.id.action_add_expense).setVisible(true);
            menu.findItem(R.id.action_category_view).setVisible(true);
            menu.findItem(R.id.action_add_category).setVisible(true);
            menu.findItem(R.id.action_edit_category).setVisible(true);
            menu.findItem(R.id.action_default_view).setVisible(false);
        } else {
            // In category view mode, show add expense, add category, and default view options.
            menu.findItem(R.id.action_add_expense).setVisible(true);
            menu.findItem(R.id.action_category_view).setVisible(false);
            menu.findItem(R.id.action_add_category).setVisible(true);
            menu.findItem(R.id.action_edit_category).setVisible(true);
            menu.findItem(R.id.action_default_view).setVisible(true);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        return true;
    }

    // Handle toolbar back navigation to return to Month from Day mode.
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            if (!isMonthMode) {
                // Switch back to Month.
                int newPageCount = (currentYear < LocalDate.now().getYear())
                        ? 12 : LocalDate.now().getMonthValue();
                setMonthMode(newPageCount, currentYear, selectedMonth);
                viewPager.setCurrentItem(selectedMonth - 1, false);
                // Hide the back icon.
                Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);
                tvPickMode.setText("Month");
                tvPickMode.setCompoundDrawablesRelativeWithIntrinsicBounds(null, monthIcon,  null, null);
                updateMonthPickerButton(currentYear, selectedMonth, currentDay);
                updateTotalsForMonthMode(currentYear, selectedMonth);
                invalidateOptionsMenu();
                return true;
            }
        } else if (id == R.id.action_add_expense) {
            showAddEditExpenseDialog(null);
            invalidateOptionsMenu();
            return true;
        } else if (id == R.id.action_category_view) {
            groupByCategory = true;
            if (isMonthMode) {
                int newPageCount = (currentYear < LocalDate.now().getYear())
                        ? 12 : LocalDate.now().getMonthValue();
                setMonthMode(newPageCount, currentYear, selectedMonth);
                viewPager.setCurrentItem(selectedMonth - 1, false);
                // Hide the back icon.
                Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);
                tvPickMode.setText("Month");
                tvPickMode.setCompoundDrawablesRelativeWithIntrinsicBounds(null, monthIcon,  null, null);
                updateMonthPickerButton(currentYear, selectedMonth, currentDay);
                updateTotalsForMonthMode(currentYear, selectedMonth);
            } else {
                switchToDayMode(currentYear, selectedMonth, selectedDay);
                // Hide the back icon.
                Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);
                tvPickMode.setText("Day");
                updateMonthPickerButton(currentYear, selectedMonth, currentDay);
                updateTotalsForDayMode(currentYear, selectedMonth, selectedDay);
            }
            invalidateOptionsMenu();
            return true;
        } else if (id == R.id.action_default_view) {
            // Switch back to default expense view.
            groupByCategory = false;
            if (isMonthMode) {
                int newPageCount = (currentYear < LocalDate.now().getYear())
                        ? 12 : LocalDate.now().getMonthValue();
                setMonthMode(newPageCount, currentYear, selectedMonth);
                viewPager.setCurrentItem(selectedMonth - 1, false);
                // Hide the back icon.
                Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);
                tvPickMode.setText("Month");
                tvPickMode.setCompoundDrawablesRelativeWithIntrinsicBounds(null, monthIcon,  null, null);
                updateMonthPickerButton(currentYear, selectedMonth, currentDay);
                updateTotalsForMonthMode(currentYear, selectedMonth);
            } else {
                switchToDayMode(currentYear, selectedMonth, selectedDay);
                // Hide the back icon.
                Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);
                tvPickMode.setText("Day");
                tvPickMode.setCompoundDrawablesRelativeWithIntrinsicBounds(null, dayIcon,  null, null);
                updateMonthPickerButton(currentYear, selectedMonth, currentDay);
                updateTotalsForDayMode(currentYear, selectedMonth, selectedDay);
            }
            invalidateOptionsMenu();
            return true;
        } else if (id == R.id.action_add_category) {
            // Handle adding a new category.
            showAddCategoryDialog();
            return true;
        } else if (id == R.id.action_edit_category) {
            showEditCategoryDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Method to show a dialog for editing an existing category.
    // The dialog shows a Spinner with existing categories and an EditText to enter a new name.
    public void showEditCategoryDialog() {
        // Inflate the custom layout.
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_category, null);
        final Spinner spinnerExisting = dialogView.findViewById(R.id.spinner_existing_categories);
        final EditText etNewName = dialogView.findViewById(R.id.et_new_category_name);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);
        Button btnSave = dialogView.findViewById(R.id.btn_save);

        // Set up the spinner with existing category names.
        List<String> categoryNames = new ArrayList<>(Category.getAllCategories().keySet());
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerExisting.setAdapter(spinnerAdapter);

        // Build the dialog.
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Category");
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String oldCategoryName = spinnerExisting.getSelectedItem().toString();
            String newCategoryName = etNewName.getText().toString().trim();

            if(newCategoryName.isEmpty()){
                Toast.makeText(MainActivity.this, "New category name is required", Toast.LENGTH_SHORT).show();
                return;
            }

            // Obtain the old category.
            Category oldCategory = Category.valueOf(oldCategoryName);
            // Get or create the new category.
            Category newCategory = Category.valueOf(newCategoryName);

            // Update the master expense map: for each expense in the old category,
            // update its category to the new category.
            if (map.containsKey(oldCategory)) {
                List<Expense> expenseList = map.get(oldCategory);
                for (Expense expense : expenseList) {
                    // Assuming Expense has a setter: setCategory(Category)
                    expense.setCategory(newCategory);
                }
                // Remove the old category entry and add/merge the new category.
                map.remove(oldCategory);
                // If the new category already exists, add expenses to its list; otherwise, create a new list.
                map.computeIfAbsent(newCategory, k -> new ArrayList<>()).addAll(expenseList);
                Toast.makeText(MainActivity.this, "Category updated to: " + newCategory.toString(), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "Selected category not found", Toast.LENGTH_SHORT).show();
            }

            refreshTotals();
            dialog.dismiss();
        });

        dialog.show();
    }

    // Optionally, if you want to add a method for creating a new category separately:
    public void showAddCategoryDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_category, null);
        final EditText etCategoryName = dialogView.findViewById(R.id.et_category_name);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);
        Button btnCreate = dialogView.findViewById(R.id.btn_create); // assume dialog_add_category.xml has a create button

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Category");
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnCreate.setOnClickListener(v -> {
            String name = etCategoryName.getText().toString().trim();
            if (name.isEmpty()){
                Toast.makeText(MainActivity.this, "Category name is required", Toast.LENGTH_SHORT).show();
                return;
            }
            Category newCategory = Category.valueOf(name);
            map.put(newCategory, new ArrayList<>());
            Toast.makeText(MainActivity.this, "Category created: " + newCategory.toString(), Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    public void showAddEditExpenseDialog(Expense storedExpense) {
        // Inflate custom view.
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_expense, null);

        // Get references to input fields.
        final EditText etName = dialogView.findViewById(R.id.et_expense_name);
        final EditText etCost = dialogView.findViewById(R.id.et_expense_cost);
        final EditText etReason = dialogView.findViewById(R.id.et_reason);
        final EditText etNotes = dialogView.findViewById(R.id.et_notes);
        final Button btnPickDate = dialogView.findViewById(R.id.btn_pick_date);
        final Spinner spinnerCategory = dialogView.findViewById(R.id.spinner_category);
        final Button btnCancel = dialogView.findViewById(R.id.btn_cancel);
        final Button btnCreate = dialogView.findViewById(R.id.btn_create);

        if (storedExpense != null) {
            btnCreate.setText(R.string.save_option);
        }

        // Setup the category spinner.
        List<String> categoryNames = new ArrayList<>(Category.getAllCategories().keySet());
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);

        // Determine the default date.
        final LocalDate defaultDate = (storedExpense != null) ? storedExpense.getExpenseDate() : LocalDate.now();
        final LocalDate[] selectedDate = { defaultDate };
        btnPickDate.setText(defaultDate.toString());

        btnPickDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            // Use stored expense date if available; otherwise, use today's date.
            int year = selectedDate[0].getYear();
            int month = selectedDate[0].getMonthValue() - 1; // DatePickerDialog expects 0-based month
            int day = selectedDate[0].getDayOfMonth();
            DatePickerDialog datePickerDialog = new DatePickerDialog(MainActivity.this,
                    (view, pickedYear, pickedMonth, pickedDay) -> {
                        selectedDate[0] = LocalDate.of(pickedYear, pickedMonth + 1, pickedDay);
                        btnPickDate.setText(selectedDate[0].toString());
                    }, year, month, day);
            datePickerDialog.show();
        });

        // Prepopulate fields if editing an existing expense.
        if (storedExpense != null) {
            etName.setText(storedExpense.getExpenseName());
            etCost.setText(storedExpense.getCost().toString());
            etReason.setText(storedExpense.getReason());
            etNotes.setText(storedExpense.getNotes());
            // Preselect category: assume spinner items are exactly the category names.
            int index = categoryNames.indexOf(storedExpense.getCategory().toString());
            if (index >= 0) {
                spinnerCategory.setSelection(index);
            }
        }

        // Build the dialog.
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();

        // Cancel button dismisses the dialog.
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // Create button: handle both add and edit.
        btnCreate.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String costStr = etCost.getText().toString().trim();
            String reason = etReason.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();
            String categoryStr = spinnerCategory.getSelectedItem().toString();

            if (name.isEmpty() || costStr.isEmpty()) {
                Toast.makeText(MainActivity.this, "Expense name and cost are required", Toast.LENGTH_SHORT).show();
                return;
            }

            BigDecimal cost = new BigDecimal(costStr);
            Expense expense;

            if (storedExpense == null) {
                // Add mode: create a new expense.
                expense = new Expense(selectedDate[0], name, Category.valueOf(categoryStr), cost, reason, notes);
                // Add to the data map.
                map.computeIfAbsent(Category.valueOf(categoryStr), k -> new ArrayList<>()).add(expense);
            } else {
                // Edit mode: update the stored expense.
                storedExpense.setExpenseName(name);
                storedExpense.setCost(cost);
                storedExpense.setReason(reason);
                storedExpense.setNotes(notes);
                storedExpense.setExpenseDate(selectedDate[0]);
                storedExpense.setCategory(Category.valueOf(categoryStr));
                expense = storedExpense;
                // If the category has changed, you might need to move the expense between lists in your map.
                // For simplicity, assume the expense reference remains in the map.
            }

            // Refresh UI
            if (tvPickMode.getText().toString().trim().equalsIgnoreCase("Month")) {
                int newPageCount = (currentYear == LocalDate.now().getYear()) ? currentMonth : 12;
                setMonthMode(newPageCount, currentYear, selectedMonth);
                viewPager.setCurrentItem(selectedMonth - 1, false);
                updateTotalsForMonthMode(currentYear, selectedMonth);
            } else {
                switchToDayMode(currentYear, selectedMonth, selectedDate[0].getDayOfMonth());
                viewPager.setCurrentItem(selectedDate[0].getDayOfMonth() - 1, false);
                updateTotalsForDayMode(currentYear, selectedMonth, selectedDate[0].getDayOfMonth());
            }

            Toast.makeText(MainActivity.this, "Expense " + (storedExpense == null ? "created" : "updated"), Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        dialog.show();
//        // Inflate custom view.
//        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_expense, null);
//
//        // Get references.
//        EditText etName = dialogView.findViewById(R.id.et_expense_name);
//        EditText etCost = dialogView.findViewById(R.id.et_expense_cost);
//        EditText etReason = dialogView.findViewById(R.id.et_reason);
//        EditText etNotes = dialogView.findViewById(R.id.et_notes);
//        Button btnPickDate = dialogView.findViewById(R.id.btn_pick_date);
//        Spinner spinnerCategory = dialogView.findViewById(R.id.spinner_category);
//        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);
//        Button btnCreate = dialogView.findViewById(R.id.btn_create);
//
//        // Setup the category spinner.
//        List<String> categoryNames = new ArrayList<>(Category.getAllCategories().keySet());
//        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
//        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//        spinnerCategory.setAdapter(spinnerAdapter);
//
//        // Setup date picker: default to today.
//        final LocalDate[] selectedDate = {LocalDate.now()};
//        btnPickDate.setText(selectedDate[0].toString());
//        btnPickDate.setOnClickListener(v -> {
//            Calendar c = Calendar.getInstance();
//            DatePickerDialog datePickerDialog = new DatePickerDialog(MainActivity.this,
//                    (view, year, month, dayOfMonth) -> {
//                        selectedDate[0] = LocalDate.of(year, month + 1, dayOfMonth);
//                        btnPickDate.setText(selectedDate[0].toString());
//                    },
//                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
//            datePickerDialog.show();
//        });
//
//        // Build the dialog.
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        builder.setView(dialogView);
//        AlertDialog dialog = builder.create();
//
//        // Cancel button.
//        btnCancel.setOnClickListener(v -> dialog.dismiss());
//
//        // Create button.
//        btnCreate.setOnClickListener(v -> {
//            String name = etName.getText().toString().trim();
//            String costStr = etCost.getText().toString().trim();
//            String reason = etReason.getText().toString().trim();
//            String notes = etNotes.getText().toString().trim();
//            String categoryName = spinnerCategory.getSelectedItem().toString();
//            if(name.isEmpty() || costStr.isEmpty()){
//                Toast.makeText(MainActivity.this, "Expense name and cost are required", Toast.LENGTH_SHORT).show();
//                return;
//            }
//            BigDecimal cost = new BigDecimal(costStr);
//            // Create expense.
//            Expense expense = new Expense(selectedDate[0], name, Category.valueOf(categoryName), cost, reason, notes);
//            // Add expense to your data map (here we add it under its category; you may need to adjust how you update your data source).
//            map.computeIfAbsent(Category.valueOf(categoryName), k -> new ArrayList<>()).add(expense);
//            // Optionally, update your UI (e.g., refresh the current fragment/adapters).
//            if(tvPickMode.getText().toString().trim().equalsIgnoreCase("Month Mode")){
//                int newPageCount = (currentYear == LocalDate.now().getYear()) ? selectedMonth : 12;
//                setMonthMode(newPageCount, currentYear, selectedMonth);
//                viewPager.setCurrentItem(selectedMonth, false);
//            } else {
//                switchToDayMode(currentYear, selectedMonth, selectedDate[0].getDayOfMonth());
//                viewPager.setCurrentItem(selectedDate[0].getDayOfMonth() - 1,false);
//            }
//            Toast.makeText(MainActivity.this, "Expense created", Toast.LENGTH_SHORT).show();
//            dialog.dismiss();
//        });
//        dialog.show();
    }

    @Override
    public List<Expense> getExpensesForMonth(int year, int month) {
        return ExpenseCalculator.getExpensesByMonth(map, year, month);
    }

    @Override
    public List<Expense> getExpensesForDay(int year, int month, int day) {
        return ExpenseCalculator.getExpensesByDate(map, year, month, day);
    }

    @Override
    public Map<Category, List<Expense>> getExpenseMap() {
        return map;
    }

    // Initialize the expense map.
    public void initializeMap() {
        map = new HashMap<>();
        List<Category> categories = new ArrayList<>(Category.getAllCategories().values());
        Random random = new Random();
        // Generate 600 fake expenses with dates before today.
        LocalDate startDate = LocalDate.of(2020, 1, 1);
        long daysBetween = ChronoUnit.DAYS.between(startDate, LocalDate.now()) + 1;
        for (int i = 0; i < 600; i++) {
            Category category = categories.get(random.nextInt(categories.size()));
            int randomDays = random.nextInt((int) daysBetween);
            LocalDate expenseDate = startDate.plusDays(randomDays);
            String expenseName = "Expense " + (i + 1);
            BigDecimal cost = BigDecimal.valueOf(10 + random.nextDouble() * 90);
            String reason = "Reason " + (i + 1);
            String notes = "Notes for expense " + (i + 1);
            Expense expense = new Expense(expenseDate, expenseName, category, cost, reason, notes);
            map.computeIfAbsent(category, k -> new ArrayList<>()).add(expense);
        }
    }

    public void refreshTotals() {
        // Depending on your current mode, recalc totals.
        if (tvPickMode.getText().toString().trim().equalsIgnoreCase("Month")) {
            updateTotalsForMonthMode(currentYear, selectedMonth);
        } else {
            int currentDisplayedDay = viewPager.getCurrentItem() + 1;
            updateTotalsForDayMode(currentYear, selectedMonth, currentDisplayedDay);
        }

    }
}


//public class MainActivity extends AppCompatActivity implements ExpenseDataProvider {
//    private Map<Category, List<Expense>> map;
//    private ViewPager2 viewPager;
//    private ExpensePageAdapter expensePageAdapter;
//    private int currentYear = LocalDate.now().getYear();
//    private Button btnMonthPicker;
//    private TabLayoutMediator tabMediator;
//
//    private TextView tvPickAMonth;
//
//    private TabLayout tabLayout;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_main);
//        initializeMap();
//
//        viewPager = findViewById(R.id.view_pager_expenses);
//        btnMonthPicker = findViewById(R.id.btn_month_picker);
//
//        // Determine initial settings based on current date.
//        int currentMonth = LocalDate.now().getMonthValue(); // 1 to 12
//        currentYear = LocalDate.now().getYear();
//        String[] monthsArray = new DateFormatSymbols().getMonths();
//        String currentMonthName = monthsArray[currentMonth - 1];
//        btnMonthPicker.setText(currentYear + " - " + currentMonthName);
//
//        // If current year is selected, use currentMonth pages; otherwise, 12 pages.
//        int pageCount = currentMonth;
//        expensePageAdapter = new ExpensePageAdapter(this, pageCount, currentYear, this);
//        viewPager.setAdapter(expensePageAdapter);
//        viewPager.setCurrentItem(currentMonth - 1, false);
//
//        // Attach TabLayoutMediator.
//        tabLayout = findViewById(R.id.tab_layout);
//        tabMediator = new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
//            // Use full month name.
//            tab.setText(monthsArray[position]);
//        });
//        tabMediator.attach();
//
//        // Update btnMonthPicker click listener to show DatePickerDialog.
//        btnMonthPicker.setOnClickListener(v -> {
//            Calendar c = Calendar.getInstance();
//            int defaultYear = c.get(Calendar.YEAR);
//            int defaultMonth = c.get(Calendar.MONTH); // 0-based
//            int defaultDay = c.get(Calendar.DAY_OF_MONTH);
//            DatePickerDialog datePickerDialog = new DatePickerDialog(MainActivity.this,
//                    (view, selectedYear, selectedMonth, selectedDay) -> {
//                        // Update the button text.
//                        btnMonthPicker.setText(selectedYear + " - " + monthsArray[selectedMonth]);
//                        // Update currentYear.
//                        currentYear = selectedYear;
//                        // Determine page count: if selected year is earlier than current, show 12 months; if current, only up to current month.
//                        int newPageCount = (selectedYear < LocalDate.now().getYear())
//                                ? 12 : LocalDate.now().getMonthValue();
//                        // Recreate adapter with new page count and year.
//                        expensePageAdapter = new ExpensePageAdapter(MainActivity.this, newPageCount, currentYear, MainActivity.this);
//                        viewPager.setAdapter(expensePageAdapter);
//                        // Update current item to the selected month (0-indexed).
//                        viewPager.setCurrentItem(selectedMonth, false);
//                        // Detach and reattach TabLayoutMediator to reflect changes.
//                        tabMediator.detach();
//                        tabMediator = new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
//                            tab.setText(monthsArray[position]);
//                        });
//                        tabMediator.attach();
//                    }, defaultYear, defaultMonth, defaultDay);
//            datePickerDialog.show();
//        });
//
//        // Update button text when swiping pages.
//        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
//            @Override
//            public void onPageSelected(int position) {
//                // Update the button text to reflect the currently visible tab.
//                btnMonthPicker.setText(currentYear + " - " + monthsArray[position]);
//            }
//        });
//
//        tvPickAMonth = findViewById(R.id.tv_pick_a_month);
//        tvPickAMonth.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                String currentText = tvPickAMonth.getText().toString().trim();
//                if (currentText.equalsIgnoreCase("Pick a month")) {
//                    tvPickAMonth.setText("Pick a day");
//                    btnMonthPicker.setText(LocalDate.now().getDayOfMonth() + " - " + currentMonthName + " - " + currentYear);
//                } else {
//                    tvPickAMonth.setText("Pick a month");
//                    btnMonthPicker.setText(currentYear + " - " + currentMonthName);
//                }
//            }
//        });
//
//    }
//
//    public void initializeMap() {
//        map = new HashMap<>();
//        // Get the preloaded categories from our Category class.
//        List<Category> categories = new ArrayList<>(Category.getAllCategories().values());
//        Random random = new Random();
//
//        // Generate 600 fake expenses.
//        for (int i = 0; i < 600; i++) {
//            // Pick a random category.
//            Category category = categories.get(random.nextInt(categories.size()));
//
//            // Randomly choose a year: 2024 or 2025.
//            int year = random.nextBoolean() ? 2024 : 2025;
//            // Random month between 1 and 12.
//            int month = random.nextInt(12) + 1;
//            // Random day between 1 and 28 (for simplicity across all months).
//            int day = random.nextInt(28) + 1;
//            LocalDate expenseDate = LocalDate.of(year, month, day);
//
//            // Create expense details.
//            String expenseName = "Expense " + (i + 1);
//            // Generate a cost between 10 and 100.
//            BigDecimal cost = BigDecimal.valueOf(10 + random.nextDouble() * 90);
//            String reason = "Reason " + (i + 1);
//            String notes = "Notes for expense " + (i + 1);
//
//            Expense expense = new Expense(expenseDate, expenseName, category, cost, reason, notes);
//
//            // Add the expense to the list corresponding to its category.
//            map.computeIfAbsent(category, k -> new ArrayList<>()).add(expense);
//        }
//    }
//
//    @Override
//    public List<Expense> getExpensesForMonth(int year, int month) {
//        return ExpenseCalculator.getExpensesByMonth(map, year, month);
//    }
//
//    @Override
//    public List<Expense> getExpensesForDay(int year, int month, int day) {
//        return ExpenseCalculator.getExpensesByDate(map, year, month, day);
//    }
//}