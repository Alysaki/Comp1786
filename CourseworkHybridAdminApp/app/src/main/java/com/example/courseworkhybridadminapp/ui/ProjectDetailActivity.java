package com.example.courseworkhybridadminapp.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.courseworkhybridadminapp.R;
import com.example.courseworkhybridadminapp.data.repository.ExpenseRepository;
import com.example.courseworkhybridadminapp.data.repository.ProjectRepository;
import com.example.courseworkhybridadminapp.model.Project;
import com.google.android.material.button.MaterialButton;

/**
 * Project Detail Screen.
 * Receives projectId via Intent, loads data, and displays all information.
 * Includes a "View Expenses" button → navigates to ExpenseListActivity.
 */
public class ProjectDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PROJECT_ID = "extra_project_id";

    // ===== UI: Information Rows =====
    private TextView tvDetailName, tvDetailStatus, tvDetailDescription;
    private TextView tvDetailBudget, tvDetailExpenseTotal, tvDetailRemaining;
    private View     cardOptional;

    // Rows using item_detail_row (label + value)
    private TextView tvManagerLabel, tvManagerValue;
    private TextView tvStartLabel,   tvStartValue;
    private TextView tvEndLabel,     tvEndValue;
    private TextView tvBudgetLabel,  tvBudgetValue;
    private TextView tvClientLabel,  tvClientValue;
    private TextView tvSpecialLabel, tvSpecialValue;
    private TextView tvCustomLabel,  tvCustomValue;

    // ===== DATA =====
    private ProjectRepository projectRepo;
    private ExpenseRepository expenseRepo;
    private int projectId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        projectId = getIntent().getIntExtra(EXTRA_PROJECT_ID, -1);
        if (projectId == -1) {
            Toast.makeText(this, "Error: Project ID not identified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        projectRepo = new ProjectRepository(this);
        expenseRepo = new ExpenseRepository(this);

        initViews();
        loadAndDisplayProject();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Project Details");
        }

        tvDetailName        = findViewById(R.id.tvDetailName);
        tvDetailStatus      = findViewById(R.id.tvDetailStatus);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvDetailBudget      = findViewById(R.id.tvDetailBudget);
        tvDetailExpenseTotal= findViewById(R.id.tvDetailExpenseTotal);
        tvDetailRemaining   = findViewById(R.id.tvDetailRemaining);
        cardOptional        = findViewById(R.id.cardOptional);

        // Map item_detail_row views via include IDs
        // Each include has a unique ID → findViewById on that include
        View rowManager   = findViewById(R.id.rowManager);
        View rowStartDate = findViewById(R.id.rowStartDate);
        View rowEndDate   = findViewById(R.id.rowEndDate);
        View rowBudget    = findViewById(R.id.rowBudget);
        View rowClient    = findViewById(R.id.rowClientDept);
        View rowSpecial   = findViewById(R.id.rowSpecialReq);
        View rowCustom    = findViewById(R.id.rowCustomFields);

        tvManagerLabel = rowManager.findViewById(R.id.tvLabel);
        tvManagerValue = rowManager.findViewById(R.id.tvValue);
        tvStartLabel   = rowStartDate.findViewById(R.id.tvLabel);
        tvStartValue   = rowStartDate.findViewById(R.id.tvValue);
        tvEndLabel     = rowEndDate.findViewById(R.id.tvLabel);
        tvEndValue     = rowEndDate.findViewById(R.id.tvValue);
        tvBudgetLabel  = rowBudget.findViewById(R.id.tvLabel);
        tvBudgetValue  = rowBudget.findViewById(R.id.tvValue);
        tvClientLabel  = rowClient.findViewById(R.id.tvLabel);
        tvClientValue  = rowClient.findViewById(R.id.tvValue);
        tvSpecialLabel = rowSpecial.findViewById(R.id.tvLabel);
        tvSpecialValue = rowSpecial.findViewById(R.id.tvValue);
        tvCustomLabel  = rowCustom.findViewById(R.id.tvLabel);
        tvCustomValue  = rowCustom.findViewById(R.id.tvValue);
    }

    /**
     * Loads project from Repository and populates the UI.
     */
    private void loadAndDisplayProject() {
        Project project = projectRepo.getProjectById(projectId);
        if (project == null) {
            Toast.makeText(this, "Error: Project not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // === Basic Information ===
        tvDetailName.setText(project.getName());
        tvDetailDescription.setText(project.getDescription());

        // Status badge with dynamic color
        tvDetailStatus.setText(project.getStatus());
        tvDetailStatus.setBackgroundColor(getStatusColor(project.getStatus()));

        // Information rows
        bindRow(tvManagerLabel, tvManagerValue, "Manager",      project.getManager());
        bindRow(tvStartLabel,   tvStartValue,   "Start Date",   project.getStartDate());
        bindRow(tvEndLabel,     tvEndValue,     "End Date",     project.getEndDate());
        bindRow(tvBudgetLabel,  tvBudgetValue,  "Budget",
                "$" + String.format("%,.0f", project.getBudget()));

        // === Optional Information ===
        boolean hasOptional = false;
        if (project.getClientDepartment() != null && !project.getClientDepartment().isEmpty()) {
            bindRow(tvClientLabel,  tvClientValue,  "Client/Dept",   project.getClientDepartment());
            hasOptional = true;
        }
        if (project.getSpecialRequirements() != null && !project.getSpecialRequirements().isEmpty()) {
            bindRow(tvSpecialLabel, tvSpecialValue, "Special Req",   project.getSpecialRequirements());
            hasOptional = true;
        }
        if (project.getCustomFields() != null && !project.getCustomFields().isEmpty()) {
            bindRow(tvCustomLabel,  tvCustomValue,  "Custom Fields", project.getCustomFields());
            hasOptional = true;
        }

        // Show optional card only if at least one field has a value
        cardOptional.setVisibility(hasOptional ? View.VISIBLE : View.GONE);

        // === Budget Summary ===
        ExpenseRepository.BudgetSummary summary = expenseRepo.getBudgetSummary(projectId);
        tvDetailBudget.setText("$" + String.format("%,.0f", summary.totalBudget));
        tvDetailExpenseTotal.setText("$" + String.format("%,.0f", summary.totalExpense));

        String remainingText = "$" + String.format("%,.0f", Math.abs(summary.remaining));
        if (summary.isOverBudget) {
            tvDetailRemaining.setText("-" + remainingText);
            tvDetailRemaining.setTextColor(Color.parseColor("#D32F2F"));
        } else {
            tvDetailRemaining.setText(remainingText);
            tvDetailRemaining.setTextColor(Color.parseColor("#388E3C"));
        }

        // === View Expenses Button ===
        MaterialButton btnViewExpenses = findViewById(R.id.btnViewExpenses);
        btnViewExpenses.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExpenseListActivity.class);
            intent.putExtra(ExpenseListActivity.EXTRA_PROJECT_ID,   project.getId());
            intent.putExtra(ExpenseListActivity.EXTRA_PROJECT_NAME, project.getName());
            startActivity(intent);
        });
    }

    /**
     * Helper: assigns label and value to an item_detail_row.
     */
    private void bindRow(TextView labelView, TextView valueView,
                         String label, String value) {
        labelView.setText(label + ":");
        valueView.setText(value != null ? value : "—");
    }

    private int getStatusColor(String status) {
        if (status == null) return Color.GRAY;
        switch (status) {
            case "Active":    return Color.parseColor("#4CAF50");
            case "Completed": return Color.parseColor("#2196F3");
            case "On Hold":   return Color.parseColor("#FF9800");
            default:          return Color.GRAY;
        }
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}