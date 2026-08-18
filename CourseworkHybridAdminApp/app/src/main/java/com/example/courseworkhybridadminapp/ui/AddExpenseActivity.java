package com.example.courseworkhybridadminapp.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.courseworkhybridadminapp.R;
import com.example.courseworkhybridadminapp.data.repository.ExpenseRepository;
import com.example.courseworkhybridadminapp.model.Expense;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

/**
 * Activity for creating a new expense or editing an existing one,
 * within the context of a specific parent project.
 */
public class AddExpenseActivity extends AppCompatActivity {

    public static final String EXTRA_PROJECT_ID = "extra_project_id";
    public static final String EXTRA_EXPENSE_ID = "extra_expense_id";

    private TextInputLayout   tilDate, tilAmount, tilCurrency, tilExpenseType,
            tilPaymentMethod, tilClaimant, tilPaymentStatus;
    private TextInputEditText etDate, etAmount, etClaimant,
            etDescription, etLocation;
    private AutoCompleteTextView actvCurrency, actvExpenseType,
            actvPaymentMethod, actvPaymentStatus;

    private ExpenseRepository expenseRepo;
    private int     projectId  = -1;
    private int     expenseId  = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        projectId  = getIntent().getIntExtra(EXTRA_PROJECT_ID, -1);
        expenseId  = getIntent().getIntExtra(EXTRA_EXPENSE_ID, -1);
        isEditMode = (expenseId != -1);

        if (projectId == -1) {
            Toast.makeText(this, "Error: parent project not specified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        expenseRepo = new ExpenseRepository(this);

        initViews();
        setupDropdowns();
        setupDatePicker();

        if (isEditMode) {
            populateFormForEdit();
        }

        MaterialButton btnSave = findViewById(R.id.btnSaveExpense);
        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(isEditMode ? "Edit Expense" : "Add Expense");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tilDate          = findViewById(R.id.tilDate);
        tilAmount        = findViewById(R.id.tilAmount);
        tilCurrency      = findViewById(R.id.tilCurrency);
        tilExpenseType   = findViewById(R.id.tilExpenseType);
        tilPaymentMethod = findViewById(R.id.tilPaymentMethod);
        tilClaimant      = findViewById(R.id.tilClaimant);
        tilPaymentStatus = findViewById(R.id.tilPaymentStatus);

        etDate           = findViewById(R.id.etDate);
        etAmount         = findViewById(R.id.etAmount);
        etClaimant       = findViewById(R.id.etClaimant);
        etDescription    = findViewById(R.id.etDescription);
        etLocation       = findViewById(R.id.etLocation);

        actvCurrency      = findViewById(R.id.actvCurrency);
        actvExpenseType   = findViewById(R.id.actvExpenseType);
        actvPaymentMethod = findViewById(R.id.actvPaymentMethod);
        actvPaymentStatus = findViewById(R.id.actvPaymentStatus);
    }

    private void setupDropdowns() {
        actvCurrency.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, Expense.CURRENCIES));
        if (!isEditMode) actvCurrency.setText(Expense.CURRENCIES[0], false);

        actvExpenseType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, Expense.EXPENSE_TYPES));
        if (!isEditMode) actvExpenseType.setText(Expense.EXPENSE_TYPES[0], false);

        actvPaymentMethod.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, Expense.PAYMENT_METHODS));
        if (!isEditMode) actvPaymentMethod.setText(Expense.PAYMENT_METHODS[0], false);

        actvPaymentStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, Expense.PAYMENT_STATUSES));
        if (!isEditMode) actvPaymentStatus.setText(Expense.PAYMENT_STATUSES[1], false);
    }

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> showDatePicker());
        tilDate.setEndIconOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, year, month, day) -> {
                    etDate.setText(String.format("%02d/%02d/%04d", day, month + 1, year));
                    tilDate.setError(null);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void populateFormForEdit() {
        Expense e = expenseRepo.getExpenseById(expenseId);
        if (e == null) {
            Toast.makeText(this, "Error: expense not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        etDate.setText(e.getDate());
        etAmount.setText(String.valueOf(e.getAmount()));
        actvCurrency.setText(e.getCurrency(), false);
        actvExpenseType.setText(e.getExpenseType(), false);
        actvPaymentMethod.setText(e.getPaymentMethod(), false);
        etClaimant.setText(e.getClaimant());
        actvPaymentStatus.setText(e.getPaymentStatus(), false);
        if (e.getDescription() != null) etDescription.setText(e.getDescription());
        if (e.getLocation()    != null) etLocation.setText(e.getLocation());
    }

    private void saveExpense() {
        String date          = getText(etDate);
        String amountStr     = getText(etAmount);
        String currency      = getText(actvCurrency);
        String expenseType   = getText(actvExpenseType);
        String paymentMethod = getText(actvPaymentMethod);
        String claimant      = getText(etClaimant);
        String paymentStatus = getText(actvPaymentStatus);
        String description   = getText(etDescription);
        String location      = getText(etLocation);

        if (!validateInputs(date, amountStr, currency, expenseType,
                paymentMethod, claimant, paymentStatus)) {
            return;
        }

        double amount = Double.parseDouble(amountStr);

        if (isEditMode) {
            Expense expense = expenseRepo.getExpenseById(expenseId);
            if (expense == null) return;

            expense.setDate(date);
            expense.setAmount(amount);
            expense.setCurrency(currency);
            expense.setExpenseType(expenseType);
            expense.setTitle(expenseType); // Using type as title
            expense.setPaymentMethod(paymentMethod);
            expense.setClaimant(claimant);
            expense.setPaymentStatus(paymentStatus);
            expense.setDescription(description.isEmpty() ? null : description);
            expense.setLocation(location.isEmpty()       ? null : location);

            int result = expenseRepo.editExpense(expense);
            if (result > 0) {
                Toast.makeText(this, "Expense updated successfully.", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error: could not update expense.", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Updated constructor call with 12 arguments
            Expense expense = new Expense(
                    projectId,
                    expenseType, // title
                    amount,
                    currency,
                    expenseType,
                    date,
                    paymentMethod,
                    claimant,
                    paymentStatus,
                    description.isEmpty() ? null : description,
                    location.isEmpty()    ? null : location,
                    null /* receiptPath */
            );

            long result = expenseRepo.addExpense(expense);
            if (result > 0) {
                Toast.makeText(this, "Expense saved successfully.", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error: could not save expense.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean validateInputs(String date, String amountStr, String currency,
                                   String expenseType, String paymentMethod,
                                   String claimant, String paymentStatus) {
        boolean valid = true;

        tilDate.setError(null);
        tilAmount.setError(null);
        tilCurrency.setError(null);
        tilExpenseType.setError(null);
        tilPaymentMethod.setError(null);
        tilClaimant.setError(null);
        tilPaymentStatus.setError(null);

        if (TextUtils.isEmpty(date)) {
            tilDate.setError("Please select a date"); valid = false;
        }
        if (TextUtils.isEmpty(amountStr)) {
            tilAmount.setError("Amount is required"); valid = false;
        } else {
            try {
                double v = Double.parseDouble(amountStr);
                if (v <= 0) { tilAmount.setError("Amount must be greater than 0"); valid = false; }
            } catch (NumberFormatException e) {
                tilAmount.setError("Enter a valid number"); valid = false;
            }
        }
        if (TextUtils.isEmpty(currency)) {
            tilCurrency.setError("Please select a currency"); valid = false;
        }
        if (TextUtils.isEmpty(expenseType)) {
            tilExpenseType.setError("Please select an expense type"); valid = false;
        }
        if (TextUtils.isEmpty(paymentMethod)) {
            tilPaymentMethod.setError("Please select a payment method"); valid = false;
        }
        if (TextUtils.isEmpty(claimant)) {
            tilClaimant.setError("Claimant name is required"); valid = false;
        }
        if (TextUtils.isEmpty(paymentStatus)) {
            tilPaymentStatus.setError("Please select a payment status"); valid = false;
        }
        return valid;
    }

    private String getText(android.widget.TextView tv) {
        return (tv == null || tv.getText() == null) ? "" : tv.getText().toString().trim();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}