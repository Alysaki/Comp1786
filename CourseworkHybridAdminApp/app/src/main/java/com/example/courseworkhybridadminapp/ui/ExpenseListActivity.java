package com.example.courseworkhybridadminapp.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.courseworkhybridadminapp.R;
import com.example.courseworkhybridadminapp.data.FirebaseSyncManager;
import com.example.courseworkhybridadminapp.data.repository.ExpenseRepository;
import com.example.courseworkhybridadminapp.model.Expense;
import com.example.courseworkhybridadminapp.ui.manager.ExpenseManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/**
 * Screen displaying the Expense list for a specific Project.
 * Receives projectId and projectName via Intent from ProjectListActivity[cite: 145].
 */
public class ExpenseListActivity extends AppCompatActivity
        implements ExpenseManager.OnExpenseActionListener {

    // Intent Keys
    public static final String EXTRA_PROJECT_ID   = "extra_project_id";
    public static final String EXTRA_PROJECT_NAME = "extra_project_name";

    private static final int REQUEST_ADD_EDIT = 200;

    // UI Components
    private RecyclerView recyclerView;
    private TextView tvEmpty, tvBudgetTotal, tvExpenseTotal, tvRemaining;
    private TextInputEditText etSearch;
    private ExpenseManager adapter;

    // Data Management
    private ExpenseRepository expenseRepo;
    private FirebaseSyncManager syncManager;
    private int projectId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_list);

        // Extract project information from Intent
        projectId = getIntent().getIntExtra(EXTRA_PROJECT_ID, -1);
        String projectName = getIntent().getStringExtra(EXTRA_PROJECT_NAME);

        if (projectId == -1) {
            Toast.makeText(this, "Error: Project ID not identified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        expenseRepo = new ExpenseRepository(this);
        syncManager = new FirebaseSyncManager(this);

        initViews(projectName);
        setupRecyclerView();
        setupSearch();

        // Load existing local expenses [cite: 142]
        loadExpenses();

        // Fetch new expenses entered by users via the Hybrid App [cite: 177, 196]
        pullExpensesFromCloud();
    }

    private void initViews(String projectName) {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Expenses: " + projectName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView    = findViewById(R.id.recyclerViewExpenses);
        tvEmpty         = findViewById(R.id.tvEmpty);
        tvBudgetTotal   = findViewById(R.id.tvBudgetTotal);
        tvExpenseTotal  = findViewById(R.id.tvExpenseTotal);
        tvRemaining     = findViewById(R.id.tvRemaining);
        etSearch        = findViewById(R.id.etSearch);

        FloatingActionButton fab = findViewById(R.id.fabAddExpense);
        fab.setOnClickListener(v -> navigateToAddExpense(null));
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseManager(this, null, this);
        recyclerView.setAdapter(adapter);
    }

    /**
     * Real-time search: listens to character input for filtering expenses[cite: 171].
     */
    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                // Refresh results whenever text changes
                String keyword = s.toString().trim();
                List<Expense> results = expenseRepo.searchExpenses(projectId, keyword);
                adapter.updateData(results);
                updateEmptyState(results);
            }
        });
    }

    private void loadExpenses() {
        List<Expense> list = expenseRepo.getExpensesByProject(projectId);
        adapter.updateData(list);
        updateEmptyState(list);
        updateBudgetSummary();
    }

    /**
     * Automatically pulls new Expenses from the Cloud (entered by users)[cite: 181, 197].
     */
    private void pullExpensesFromCloud() {
        // Checking for network status before connecting as required by specs [cite: 180]
        syncManager.pullExpensesForProject(projectId, new FirebaseSyncManager.SyncCallback() {
            @Override
            public void onSuccess(int projectsSynced, int expensesSynced) {
                if (expensesSynced > 0) {
                    Toast.makeText(ExpenseListActivity.this,
                            "Downloaded " + expensesSynced + " new user entries!",
                            Toast.LENGTH_LONG).show();
                    // Refresh UI and recalculate budget
                    loadExpenses();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(ExpenseListActivity.this, "Sync failed: " + errorMessage, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNoConnection() {
                // Silently ignore connectivity issues to maintain user experience [cite: 113]
            }
        });
    }

    /**
     * Updates the budget summary card at the top of the UI.
     */
    private void updateBudgetSummary() {
        ExpenseRepository.BudgetSummary summary = expenseRepo.getBudgetSummary(projectId);

        tvBudgetTotal.setText(String.format("$%,.0f", summary.totalBudget));
        tvExpenseTotal.setText(String.format("$%,.0f", summary.totalExpense));

        // Update color based on budget threshold
        String remainingText = String.format("$%,.0f", Math.abs(summary.remaining));
        if (summary.isOverBudget) {
            tvRemaining.setText("-" + remainingText);
            tvRemaining.setTextColor(0xFFD32F2F); // Red for over-budget
        } else {
            tvRemaining.setText(remainingText);
            tvRemaining.setTextColor(0xFF388E3C); // Green if within budget
        }
    }

    private void updateEmptyState(List<Expense> list) {
        if (list.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public void onEditClick(Expense expense) {
        navigateToAddExpense(expense);
    }

    @Override
    public void onDeleteClick(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Deletion")
                .setMessage("Remove expense \"" + expense.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    boolean success = expenseRepo.removeExpense(expense.getId());
                    if (success) {
                        Toast.makeText(this, "Expense deleted.", Toast.LENGTH_SHORT).show();
                        loadExpenses();
                    } else {
                        Toast.makeText(this, "Error during deletion.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void navigateToAddExpense(Expense expense) {
        Intent intent = new Intent(this, AddExpenseActivity.class);
        intent.putExtra(AddExpenseActivity.EXTRA_PROJECT_ID, projectId);
        if (expense != null) {
            intent.putExtra(AddExpenseActivity.EXTRA_EXPENSE_ID, expense.getId());
        }
        startActivityForResult(intent, REQUEST_ADD_EDIT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ADD_EDIT && resultCode == RESULT_OK) {
            loadExpenses();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}